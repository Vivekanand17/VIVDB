package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.dto.schema.SchemaResponse;
import nl2sql.nl2sql.model.DatabaseType;
import java.sql.*;
import java.util.*;

abstract class AbstractJdbcConnector implements DatabaseConnector {
    protected abstract String jdbcUrl(ConnectionSpec spec);
    @Override public void testConnection(ConnectionSpec spec) throws SQLException { try (Connection ignored = openSqlConnection(spec)) { } }
    @Override public Connection openSqlConnection(ConnectionSpec spec) throws SQLException { return DriverManager.getConnection(jdbcUrl(spec), spec.username(), spec.password()); }
    @Override public SchemaResponse discoverSchema(ConnectionSpec spec) throws SQLException {
        try (Connection connection = openSqlConnection(spec)) {
            DatabaseMetaData meta = connection.getMetaData(); List<SchemaResponse.TableInfo> tables = new ArrayList<>();
            try (ResultSet tableRs = meta.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE", "VIEW"})) {
                while (tableRs.next()) {
                    String table = tableRs.getString("TABLE_NAME"); Set<String> primaryKeys = new HashSet<>();
                    try (ResultSet keys = meta.getPrimaryKeys(connection.getCatalog(), null, table)) { while (keys.next()) primaryKeys.add(keys.getString("COLUMN_NAME")); }
                    List<SchemaResponse.ColumnInfo> columns = new ArrayList<>();
                    try (ResultSet cols = meta.getColumns(connection.getCatalog(), null, table, "%")) {
                        while (cols.next()) columns.add(new SchemaResponse.ColumnInfo(cols.getString("COLUMN_NAME"), cols.getString("TYPE_NAME"), cols.getInt("COLUMN_SIZE"), "YES".equalsIgnoreCase(cols.getString("IS_NULLABLE")), primaryKeys.contains(cols.getString("COLUMN_NAME"))));
                    }
                    List<SchemaResponse.RelationshipInfo> relationships = new ArrayList<>();
                    try (ResultSet imported = meta.getImportedKeys(connection.getCatalog(), null, table)) {
                        while (imported.next()) relationships.add(new SchemaResponse.RelationshipInfo(imported.getString("FKCOLUMN_NAME"), imported.getString("PKTABLE_NAME"), imported.getString("PKCOLUMN_NAME")));
                    }
                    tables.add(new SchemaResponse.TableInfo(table, tableRs.getString("TABLE_TYPE"), columns, relationships));
                }
            }
            return new SchemaResponse(spec.type().name(), spec.database(), tables);
        }
    }

    @Override public List<Map<String, Object>> executeQuery(ConnectionSpec spec, String query) throws SQLException {
        try (Connection connection = openSqlConnection(spec); Statement statement = connection.createStatement()) {
            if (spec.type() != DatabaseType.SQLITE) connection.setReadOnly(true);
            statement.setQueryTimeout(30);
            try (ResultSet results = statement.executeQuery(query)) {
                ResultSetMetaData metadata = results.getMetaData(); List<Map<String, Object>> rows = new ArrayList<>();
                while (results.next()) { Map<String, Object> row = new LinkedHashMap<>(); for (int i = 1; i <= metadata.getColumnCount(); i++) row.put(metadata.getColumnLabel(i), results.getObject(i)); rows.add(row); }
                return rows;
            }
        }
    }

    @Override public List<Map<String, Object>> explainQuery(ConnectionSpec spec, String query) throws SQLException {
        String explain = spec.type() == nl2sql.nl2sql.model.DatabaseType.SQLITE ? "EXPLAIN QUERY PLAN " + query : "EXPLAIN " + query;
        return executeQuery(spec, explain);
    }
}
