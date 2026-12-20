package nl2sql.nl2sql.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl2sql.nl2sql.dto.Dialect;
import nl2sql.nl2sql.dto.TranslateRequest;
import nl2sql.nl2sql.dto.TranslateResponse;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.connector.ConnectionSpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class TranslateService {

    // 🔹 NEW GROQ URL
    private static final String GROQ_API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    // 🔹 Load key from application.yml
    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.model:openai/gpt-oss-120b}")
    private String groqModel;

    private final SchemaService schemaService;
    private final ConnectionService connectionService;
    private final ObjectMapper mapper = new ObjectMapper();

    public TranslateService(SchemaService schemaService, ConnectionService connectionService) {
        this.schemaService = schemaService;
        this.connectionService = connectionService;
    }

    public TranslateResponse translate(TranslateRequest request) {
        return translate(request, null);
    }

    public TranslateResponse translate(TranslateRequest request, AppUser user) {
        RestTemplate restTemplate = new RestTemplate();
        long start = System.currentTimeMillis();

        Dialect dialect = request.dialect();
        String dialectName = (dialect != null) ? dialect.name() : "MYSQL";
        String text = request.text() != null ? request.text() : "";
        String queryType = request.queryType() != null ? request.queryType().toUpperCase() : "SELECT";

        // 🔹 Fetch DB schema
        String schemaSummary;
        try {
            if (request.connectionId() != null) {
                if (user == null) throw new IllegalArgumentException("An authenticated saved connection is required.");
                ConnectionSpec saved = connectionService.spec(user, request.connectionId());
                dialectName = saved.type().name();
                schemaSummary = connectionService.schemaSummary(user, request.connectionId());
            } else {
                String jdbcUrl = schemaService.toJdbcUrl(request.host(), request.port(), request.database());
                schemaSummary = schemaService.fetchSchemaSummary(jdbcUrl, request.username(), request.password(), 50, 50);
            }
        } catch (Exception e) {
            return new TranslateResponse("", dialectName, groqModel, System.currentTimeMillis() - start,
                    "Unable to load database schema: " + safeMessage(e), "", null, null, null, null, null);
        }

        // 🔹 Build prompt (same logic as before)
        String prompt;
        String databaseInstructions = "MONGODB".equalsIgnoreCase(dialectName)
                ? "For MongoDB, return a read-only SQL-like SELECT using collection names, optional equality WHERE, and optional LIMIT."
                : "Use the target database's SQL dialect.";
        if (request.optimize()) {
            prompt = """
                You are a SQL optimization engine.
                Return a STRICT JSON object with ALL of the following fields ALWAYS present:
                  "optimized_sql": string,
                  "suggestions": array of strings,
                  "indexes": array of strings,
                  "complexity": string,
                  "cost": string,
                  "explanation": string
                
                SQL Query:
                %s
                """.formatted(text);
        } else {
            prompt = String.format("""
                You are an expert at generating correct %s queries for the target database.
                %s
                Below is the **actual schema** of the target database.
                
                === SCHEMA START ===
                %s
                === SCHEMA END ===
                
                Return STRICT JSON ONLY:
                {
                  "sql": "...",
                  "explanation": "..."
                }
                
                User intent: %s
                """, queryType, databaseInstructions, schemaSummary, text);
        }

        // 🔹 Build Groq request body
        Map<String, Object> body = new HashMap<>();
        body.put("model", groqModel);




        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));
        body.put("messages", messages);

        // 🔹 Headers with authentication
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        // 🔹 Call Groq API
        ResponseEntity<Map> response;
        try {
            response = restTemplate.postForEntity(GROQ_API_URL, entity, Map.class);
        } catch (Exception e) {
            return new TranslateResponse(
                    "Groq API call failed: " + e.getMessage(),
                    dialectName,
                    groqModel,
                    System.currentTimeMillis() - start,
                    "Request failed",
                    null, null, null, null, null, null
            );
        }

        String rawJson = "";
        try {
            var choices = (List<Map<String, Object>>) response.getBody().get("choices");
            var message = (Map<String, Object>) choices.get(0).get("message");
            rawJson = message.get("content").toString().trim();
        } catch (Exception e) {
            return new TranslateResponse(
                    "Groq response error: " + e.getMessage(),
                    dialectName,
                    groqModel,
                    System.currentTimeMillis() - start,
                    "Invalid response format",
                    null, null, null, null, null, null
            );
        }

        // 🔹 Clean up JSON
        rawJson = rawJson.replace("```json", "").replace("```", "").trim();

        JsonNode root;
        try {
            root = mapper.readTree(rawJson);
        } catch (Exception e) {
            return new TranslateResponse(
                    "JSON Parse Error: " + e.getMessage() + "\nRAW: " + rawJson,
                    dialectName,
                    groqModel,
                    System.currentTimeMillis() - start,
                    "Failed to parse model output",
                    null, null, null, null, null, null
            );
        }

        long latency = System.currentTimeMillis() - start;

        // 🔹 Normal mode
        if (!request.optimize()) {
            return new TranslateResponse(
                    root.path("sql").asText(""),
                    dialectName,
                    groqModel,
                    latency,
                    null,
                    root.path("explanation").asText(""),
                    null,
                    null,
                    null,
                    null,
                    null
            );
        }

        // 🔹 Optimization mode
        List<String> suggestions = new ArrayList<>();
        List<String> indexes = new ArrayList<>();

        if (root.has("suggestions"))
            root.get("suggestions").forEach(n -> suggestions.add(n.asText()));

        if (root.has("indexes"))
            root.get("indexes").forEach(n -> indexes.add(n.asText()));

        return new TranslateResponse(
                root.path("sql").asText(""),
                dialectName,
                "llama-3.1-70b-versatile",
                latency,
                null,
                root.path("explanation").asText(""),
                root.path("optimized_sql").asText(""),
                suggestions,
                indexes,
                root.path("complexity").asText("Unknown"),
                root.path("cost").asText("Unknown")
        );
    }

    private String safeMessage(Exception e) {
        String message = e.getMessage() == null ? "Database operation failed" : e.getMessage();
        return message.length() > 500 ? message.substring(0, 500) : message;
    }
}
