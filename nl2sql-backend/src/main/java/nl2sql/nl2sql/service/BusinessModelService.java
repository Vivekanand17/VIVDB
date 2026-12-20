package nl2sql.nl2sql.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import nl2sql.nl2sql.dto.BusinessModelRequest;
import nl2sql.nl2sql.dto.BusinessModelResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BusinessModelService {

    private static final String GROQ_API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.model:openai/gpt-oss-120b}")
    private String groqModel;

    private final ObjectMapper mapper = new ObjectMapper();

    public BusinessModelResponse generateSchema(BusinessModelRequest request) {
        RestTemplate restTemplate = new RestTemplate();
        long start = System.currentTimeMillis();
        String modelName = request.modelName() == null ? "" : request.modelName().trim();

        String prompt = """
                You are an expert database architect. Design a database that is specifically
                related to this selected business model, and do not reuse a generic description:

                %s

                Return one valid JSON object only, with exactly these top-level fields:
                {
                  "entities": [
                    {
                      "name": "table_name",
                      "attributes": [
                        {"name":"id", "data_type":"INT", "PK":true, "FK":"", "AI":true,
                         "unique":false, "not_null":true, "default":""}
                      ]
                    }
                  ],
                  "relationships": [
                    {"from_entity":"child_table", "from_column":"parent_id",
                     "to_entity":"parent_table", "to_column":"id", "type":"many-to-one"}
                  ],
                  "description": "Explain how this schema supports the selected business model.",
                  "sql_script": "Complete valid MySQL CREATE TABLE statements with primary and foreign keys."
                }

                Requirements:
                - Include 5-12 concrete entities relevant to the selected business model.
                - Include useful attributes for every entity, not empty arrays.
                - Every relationship must reference entity names that exist in entities.
                - Use the exact keys shown above. Do not use columns, from_table, or to_table.
                - Make the description specific to the selected business model.
                - Output JSON only. Do not use markdown fences or commentary.
                """.formatted(modelName);

        Map<String, Object> body = new HashMap<>();
        body.put("model", groqModel);
        body.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        body.put("temperature", 0.1);
        body.put("response_format", Map.of("type", "json_object"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(groqApiKey);

        String schemaDescription;
        String sqlScript;
        String error = null;

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    GROQ_API_URL,
                    new HttpEntity<>(body, headers),
                    Map.class
            );

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            String raw = ((Map<String, Object>) choices.get(0).get("message"))
                    .get("content").toString();

            JsonNode root = parseJson(raw);
            ObjectNode normalized = normalizeSchema(root, modelName);
            sqlScript = normalized.path("sql_script").asText("");
            if (sqlScript.isBlank()) {
                sqlScript = buildSqlScript(normalized);
            }
            normalized.remove("sql_script");
            schemaDescription = mapper.writeValueAsString(normalized);
        } catch (Exception e) {
            schemaDescription = "{\"entities\":[],\"relationships\":[],\"description\":\"\"}";
            sqlScript = "";
            error = "Error generating schema: " + e.getMessage();
        }

        return new BusinessModelResponse(
                modelName,
                schemaDescription,
                null,
                System.currentTimeMillis() - start,
                error,
                sqlScript
        );
    }

    private JsonNode parseJson(String raw) throws Exception {
        String cleaned = raw.replace("```json", "").replace("```", "").trim();
        int first = cleaned.indexOf('{');
        int last = cleaned.lastIndexOf('}');
        if (first >= 0 && last > first) {
            cleaned = cleaned.substring(first, last + 1);
        }
        return mapper.readTree(cleaned);
    }

    private ObjectNode normalizeSchema(JsonNode root, String modelName) {
        ObjectNode normalized = mapper.createObjectNode();
        ArrayNode entities = normalized.putArray("entities");

        for (JsonNode entity : root.path("entities")) {
            ObjectNode normalizedEntity = entities.addObject();
            normalizedEntity.put("name", firstText(entity, "name", "table", "entity"));
            ArrayNode attributes = normalizedEntity.putArray("attributes");
            JsonNode source = entity.path("attributes").isArray()
                    ? entity.path("attributes") : entity.path("columns");

            for (JsonNode attr : source) {
                ObjectNode normalizedAttr = attributes.addObject();
                String rawFlags = attr.path("attributes").asText("").toUpperCase();
                normalizedAttr.put("name", firstText(attr, "name", "column"));
                normalizedAttr.put("data_type", firstText(attr, "data_type", "type", "dataType"));
                normalizedAttr.put("PK", booleanValue(attr, rawFlags, "PK", "primaryKey", "primary_key", "PRIMARY KEY"));
                normalizedAttr.put("FK", firstText(attr, "FK", "foreignKey", "foreign_key"));
                normalizedAttr.put("AI", booleanValue(attr, rawFlags, "AI", "autoIncrement", "auto_increment", "AUTO_INCREMENT"));
                normalizedAttr.put("unique", booleanValue(attr, rawFlags, "unique", "UNIQUE"));
                normalizedAttr.put("not_null", booleanValue(attr, rawFlags, "not_null", "notNull", "NOT NULL"));
                normalizedAttr.put("default", attr.path("default").asText(""));
            }
        }

        ArrayNode relationships = normalized.putArray("relationships");
        for (JsonNode rel : root.path("relationships")) {
            ObjectNode normalizedRel = relationships.addObject();
            normalizedRel.put("from_entity", firstText(rel, "from_entity", "from_table", "from"));
            normalizedRel.put("from_column", firstText(rel, "from_column", "source_column"));
            normalizedRel.put("to_entity", firstText(rel, "to_entity", "to_table", "to"));
            normalizedRel.put("to_column", firstText(rel, "to_column", "target_column"));
            normalizedRel.put("type", firstText(rel, "type", "cardinality"));
        }

        deriveMissingRelationships(entities, relationships);

        String description = root.path("description").asText("").trim();
        if (description.isBlank()) {
            String names = java.util.stream.StreamSupport.stream(entities.spliterator(), false)
                    .map(entity -> entity.path("name").asText())
                    .filter(name -> !name.isBlank())
                    .collect(java.util.stream.Collectors.joining(", "));
            description = "Database schema designed for " + modelName
                    + ". It includes these related entities: " + names + ".";
        }
        normalized.put("description", description);
        normalized.put("sql_script", root.path("sql_script").asText(""));
        return normalized;
    }

    private void deriveMissingRelationships(ArrayNode entities, ArrayNode relationships) {
        for (JsonNode childEntity : entities) {
            String childName = childEntity.path("name").asText("");
            for (JsonNode attr : childEntity.path("attributes")) {
                String column = attr.path("name").asText("");
                if (!column.endsWith("_id") || "id".equals(column)) continue;

                String parentBase = column.substring(0, column.length() - 3);
                JsonNode parentEntity = findEntity(entities, parentBase);
                if (parentEntity == null) continue;

                String parentName = parentEntity.path("name").asText("");
                if (hasRelationship(relationships, childName, parentName, column, "id")) continue;

                ObjectNode relationship = relationships.addObject();
                relationship.put("from_entity", childName);
                relationship.put("from_column", column);
                relationship.put("to_entity", parentName);
                relationship.put("to_column", "id");
                relationship.put("type", "many-to-one");

                if (attr instanceof ObjectNode objectAttr && objectAttr.path("FK").asText().isBlank()) {
                    objectAttr.put("FK", parentName + ".id");
                }
            }
        }
    }

    private JsonNode findEntity(ArrayNode entities, String parentBase) {
        for (JsonNode entity : entities) {
            String name = entity.path("name").asText("").toLowerCase();
            String singular = name.endsWith("s") ? name.substring(0, name.length() - 1) : name;
            if (name.equals(parentBase.toLowerCase()) || singular.equals(parentBase.toLowerCase())) {
                return entity;
            }
        }
        return null;
    }

    private boolean hasRelationship(ArrayNode relationships, String from, String to,
                                    String fromColumn, String toColumn) {
        for (JsonNode relationship : relationships) {
            if (from.equalsIgnoreCase(relationship.path("from_entity").asText())
                    && to.equalsIgnoreCase(relationship.path("to_entity").asText())
                    && fromColumn.equalsIgnoreCase(relationship.path("from_column").asText())
                    && toColumn.equalsIgnoreCase(relationship.path("to_column").asText())) {
                return true;
            }
        }
        return false;
    }

    private String firstText(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && !value.isNull() && !value.asText().isBlank()) {
                return value.asText();
            }
        }
        return "";
    }

    private boolean booleanValue(JsonNode node, String flags, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && !value.isNull()) {
                if (value.isBoolean()) return value.asBoolean();
                if ("true".equalsIgnoreCase(value.asText())) return true;
            }
        }
        return !flags.isBlank() && java.util.Arrays.stream(names).anyMatch(flags::contains);
    }

    private String buildSqlScript(ObjectNode schema) {
        StringBuilder sql = new StringBuilder();
        for (JsonNode entity : schema.path("entities")) {
            String table = entity.path("name").asText("table_name");
            sql.append("CREATE TABLE IF NOT EXISTS `").append(table).append("` (\n");
            JsonNode attributes = entity.path("attributes");
            for (int i = 0; i < attributes.size(); i++) {
                JsonNode attr = attributes.get(i);
                sql.append("  `").append(attr.path("name").asText("column")).append("` ")
                        .append(attr.path("data_type").asText("VARCHAR(255)"));
                if (attr.path("not_null").asBoolean(false)) sql.append(" NOT NULL");
                if (attr.path("unique").asBoolean(false)) sql.append(" UNIQUE");
                if (attr.path("AI").asBoolean(false)) sql.append(" AUTO_INCREMENT");
                if (attr.path("PK").asBoolean(false)) sql.append(" PRIMARY KEY");
                if (i < attributes.size() - 1) sql.append(',');
                sql.append('\n');
            }
            sql.append(");\n\n");
        }
        return sql.toString().trim();
    }
}
