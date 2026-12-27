package nl2sql.nl2sql;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl2sql.nl2sql.dto.TranslateResponse;
import nl2sql.nl2sql.service.TranslateService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties = "app.security.credential-encryption-key=test-credential-key-long-enough-for-aes")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QueryHistoryRecordingTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean TranslateService translateService;
    @TempDir Path dir;
    private String token;
    private String database;
    private long connectionId;

    @BeforeEach
    void setUp() throws Exception {
        database = dir.resolve("shop.sqlite").toString();
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + database); var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE customers (id INTEGER PRIMARY KEY, name TEXT)");
            statement.executeUpdate("INSERT INTO customers VALUES (1, 'Ada')");
        }
        token = send(post("/api/auth/register"), Map.of("name", "Test", "email", UUID.randomUUID() + "@example.com", "password", "Str0ng-test-pass!")).get("accessToken").asText();
        Map<String, Object> connection = new HashMap<>(database());
        connection.put("name", "shop");
        connectionId = send(post("/api/connections"), connection).get("id").asLong();
    }

    @Test
    void everyExecutionOnASavedConnectionIsRecordedOnce() throws Exception {
        assertTrue(execute("SELECT * FROM customers", connectionId).get("success").asBoolean());
        assertFalse(execute("SELECT * FROM missing", connectionId).get("success").asBoolean());
        assertFalse(execute("DELETE FROM customers", connectionId).get("success").asBoolean());

        assertEquals(List.of("DELETE FROM customers|FAILED|0", "SELECT * FROM missing|FAILED|0", "SELECT * FROM customers|SUCCESS|1"), history());
    }

    @Test
    void executionWithoutASavedConnectionIsRecorded() throws Exception {
        assertTrue(execute("INSERT INTO customers VALUES (2, 'Bob')", null).get("success").asBoolean());
        assertEquals(List.of("INSERT INTO customers VALUES (2, 'Bob')|SUCCESS|0"), history());
    }

    @Test
    void conversionsAreRecordedWithoutCountingAsExecutions() throws Exception {
        when(translateService.translate(any(), any())).thenReturn(translation("SELECT 1", null));
        send(post("/api/translate"), Map.of("text", "one", "dialect", "MYSQL"));
        // The execution that follows a conversion on a saved connection is the recorded entry.
        send(post("/api/translate"), Map.of("text", "one", "dialect", "MYSQL", "connectionId", connectionId));
        when(translateService.translate(any(), any())).thenReturn(translation("Groq API call failed", "Request failed"));
        send(post("/api/translate"), Map.of("text", "one", "dialect", "MYSQL"));

        assertEquals(List.of("SELECT 1|GENERATED|0"), history());
        assertEquals(0, send(get("/api/analytics/dashboard"), null).get("totalQueries").asInt());
    }

    private TranslateResponse translation(String sql, String warning) {
        return new TranslateResponse(sql, "MYSQL", "model", 5, warning, "", null, null, null, null, null);
    }

    private Map<String, Object> database() {
        return Map.of("dbType", "SQLITE", "host", "localhost", "port", "0", "database", database, "username", "sa", "password", "");
    }

    private JsonNode execute(String sql, Long connection) throws Exception {
        Map<String, Object> body = new HashMap<>(database());
        body.put("sql", sql);
        body.put("queryType", sql.substring(0, 6).toLowerCase());
        body.put("connectionId", connection);
        return send(post("/api/execute"), body);
    }

    private List<String> history() throws Exception {
        List<String> entries = new ArrayList<>();
        send(get("/api/query-history"), null).forEach(q -> entries.add(q.get("sql").asText() + "|" + q.get("status").asText() + "|" + q.get("rowCount").asInt()));
        return entries;
    }

    private JsonNode send(MockHttpServletRequestBuilder request, Object body) throws Exception {
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        var response = mvc.perform(request).andReturn().getResponse();
        assertTrue(response.getStatus() < 300, response.getStatus() + ": " + response.getContentAsString());
        return json.readTree(response.getContentAsString());
    }
}
