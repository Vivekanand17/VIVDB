package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.model.DatabaseType;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;

class ConnectorIntegrationTests {
    @Test
    void sqliteConnectorDiscoversColumnsKeysRelationshipsAndReadsRows() throws Exception {
        Path database = Files.createTempFile("vivdb-connector-", ".sqlite");
        ConnectionSpec spec = new ConnectionSpec(DatabaseType.SQLITE, "localhost", "0", database.toString(), "", "");
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + database)) {
            connection.createStatement().executeUpdate("CREATE TABLE customers (id INTEGER PRIMARY KEY, name TEXT NOT NULL)");
            connection.createStatement().executeUpdate("CREATE TABLE orders (id INTEGER PRIMARY KEY, customer_id INTEGER, FOREIGN KEY(customer_id) REFERENCES customers(id))");
            connection.createStatement().executeUpdate("INSERT INTO customers VALUES (1, 'Ada')");
        }
        SqliteConnector connector = new SqliteConnector();
        var schema = connector.discoverSchema(spec);
        assertEquals("SQLITE", schema.databaseType());
        assertTrue(schema.tables().stream().anyMatch(table -> table.name().equalsIgnoreCase("customers") && table.columns().stream().anyMatch(column -> column.primaryKey())));
        assertTrue(schema.tables().stream().flatMap(table -> table.relationships().stream()).anyMatch(relationship -> relationship.referencedTable().equalsIgnoreCase("customers")));
        assertEquals(1, connector.executeQuery(spec, "SELECT * FROM customers").size());
        Files.deleteIfExists(database);
    }

    @Test
    void mongoConnectorRejectsWriteQueriesBeforeConnecting() {
        MongoDbConnector connector = new MongoDbConnector();
        ConnectionSpec spec = new ConnectionSpec(DatabaseType.MONGODB, "localhost", "27017", "vivdb", "", "");
        assertThrows(IllegalArgumentException.class, () -> connector.executeQuery(spec, "DROP COLLECTION users"));
    }
}
