package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.dto.schema.SchemaResponse;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface DatabaseConnector {
    boolean supports(ConnectionSpec spec);
    void testConnection(ConnectionSpec spec) throws Exception;
    SchemaResponse discoverSchema(ConnectionSpec spec) throws Exception;
    default List<Map<String, Object>> executeQuery(ConnectionSpec spec, String query) throws Exception {
        throw new UnsupportedOperationException("Query execution is not supported for this database connector");
    }
    default List<Map<String, Object>> explainQuery(ConnectionSpec spec, String query) throws Exception {
        throw new UnsupportedOperationException("Execution plans are not supported for this database connector");
    }
    default java.sql.Connection openSqlConnection(ConnectionSpec spec) throws SQLException {
        throw new UnsupportedOperationException("SQL execution is not supported for this database connector");
    }
}
