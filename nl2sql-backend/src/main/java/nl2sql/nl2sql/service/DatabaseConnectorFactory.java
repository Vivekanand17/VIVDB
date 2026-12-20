package nl2sql.nl2sql.service;

import nl2sql.nl2sql.connector.DatabaseConnector;
import nl2sql.nl2sql.connector.ConnectionSpec;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DatabaseConnectorFactory {
    private final List<DatabaseConnector> connectors;
    public DatabaseConnectorFactory(List<DatabaseConnector> connectors) { this.connectors = connectors; }
    public DatabaseConnector forConnection(ConnectionSpec spec) {
        return connectors.stream().filter(c -> c.supports(spec)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported database type: " + spec.type()));
    }
}
