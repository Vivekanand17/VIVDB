package nl2sql.nl2sql.connector;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import nl2sql.nl2sql.dto.schema.SchemaResponse;
import nl2sql.nl2sql.model.DatabaseType;
import org.bson.Document;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MongoDbConnector implements DatabaseConnector {
    @Override public boolean supports(ConnectionSpec spec) { return spec.type() == DatabaseType.MONGODB; }
    private String uri(ConnectionSpec spec) {
        String credentials = spec.username() == null || spec.username().isBlank() ? "" :
                java.net.URLEncoder.encode(spec.username(), java.nio.charset.StandardCharsets.UTF_8) + ":" +
                java.net.URLEncoder.encode(spec.password() == null ? "" : spec.password(), java.nio.charset.StandardCharsets.UTF_8) + "@";
        return "mongodb://" + credentials + spec.host() + ":" + spec.port();
    }
    @Override public void testConnection(ConnectionSpec spec) {
        try (MongoClient client = MongoClients.create(uri(spec))) { client.getDatabase(spec.database()).runCommand(new Document("ping", 1)); }
    }
    @Override public SchemaResponse discoverSchema(ConnectionSpec spec) {
        try (MongoClient client = MongoClients.create(uri(spec))) {
            MongoDatabase db = client.getDatabase(spec.database());
            List<SchemaResponse.TableInfo> tables = new ArrayList<>();
            for (String collection : db.listCollectionNames()) {
                List<SchemaResponse.ColumnInfo> columns = new ArrayList<>();
                Document sample = db.getCollection(collection).find().first();
                if (sample != null) sample.forEach((key, value) -> columns.add(new SchemaResponse.ColumnInfo(key, value == null ? "null" : value.getClass().getSimpleName(), null, true, "_id".equals(key))));
                tables.add(new SchemaResponse.TableInfo(collection, "COLLECTION", columns, List.of()));
            }
            return new SchemaResponse(spec.type().name(), spec.database(), tables);
        }
    }

    @Override public List<Map<String, Object>> executeQuery(ConnectionSpec spec, String query) {
        Matcher matcher = Pattern.compile("(?i)^\\s*select\\s+(.+?)\\s+from\\s+([a-zA-Z0-9_.$-]+)(?:\\s+where\\s+([a-zA-Z0-9_.$-]+)\\s*=\\s*('(?:''|[^'])*'|\\d+(?:\\.\\d+)?))?(?:\\s+limit\\s+(\\d+))?\\s*;?\\s*$").matcher(query);
        if (!matcher.matches()) throw new IllegalArgumentException("MongoDB supports read-only SELECT queries in this mode");
        String fields = matcher.group(1).trim(); String collectionName = matcher.group(2); String whereField = matcher.group(3); String whereValue = matcher.group(4); int limit = matcher.group(5) == null ? 1000 : Math.min(Integer.parseInt(matcher.group(5)), 10000);
        try (MongoClient client = MongoClients.create(uri(spec))) {
            List<Map<String, Object>> rows = new ArrayList<>();
            var filter = whereField == null ? new Document() : new Document(whereField, parseValue(whereValue));
            for (Document doc : client.getDatabase(spec.database()).getCollection(collectionName).find(filter).limit(limit)) {
                Map<String, Object> row = new LinkedHashMap<>();
                if ("*".equals(fields)) doc.forEach(row::put); else for (String field : fields.split(",")) row.put(field.trim(), doc.get(field.trim()));
                rows.add(row);
            }
            return rows;
        }
    }

    private Object parseValue(String value) {
        if (value == null) return null;
        if (value.startsWith("'") && value.endsWith("'")) return value.substring(1, value.length() - 1).replace("''", "'");
        return value.contains(".") ? Double.valueOf(value) : Long.valueOf(value);
    }
}
