package nl2sql.nl2sql.service;

import nl2sql.nl2sql.connector.ConnectionSpec;
import nl2sql.nl2sql.model.DatabaseType;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Service
public class DatabaseService {
    private final DatabaseConnectorFactory connectorFactory;

    public DatabaseService(DatabaseConnectorFactory connectorFactory) { this.connectorFactory = connectorFactory; }

    // ✅ Test if a connection is successful
    public boolean testConnection(String host, String port, String database, String username, String password) {
        return testConnection(DatabaseType.MYSQL, host, port, database, username, password);
    }

    public boolean testConnection(DatabaseType type, String host, String port, String database, String username, String password) {
        try { connectorFactory.forConnection(new ConnectionSpec(type, host, port, database, username, password)).testConnection(new ConnectionSpec(type, host, port, database, username, password)); return true; }
        catch (Exception e) { return false; }
    }


    // ✅ Return a live JDBC connection for executing queries
    public Connection getConnection(String host, String port, String database, String username, String password) throws SQLException {
        return getConnection(DatabaseType.MYSQL, host, port, database, username, password);
    }

    public Connection getConnection(DatabaseType type, String host, String port, String database, String username, String password) throws SQLException {
        ConnectionSpec spec = new ConnectionSpec(type, host, port, database, username, password);
        return connectorFactory.forConnection(spec).openSqlConnection(spec);
    }
}
