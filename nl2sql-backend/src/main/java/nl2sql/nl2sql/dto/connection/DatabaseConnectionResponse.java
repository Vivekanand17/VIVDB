package nl2sql.nl2sql.dto.connection;

import nl2sql.nl2sql.model.DatabaseConnection;
import java.time.Instant;

public record DatabaseConnectionResponse(Long id, String name, String dbType, String host, String port,
                                         String database, String username, Instant createdAt, Instant updatedAt) {
    public static DatabaseConnectionResponse from(DatabaseConnection c) {
        return new DatabaseConnectionResponse(c.getId(), c.getName(), c.getDbType().name(), c.getHost(), c.getPort(),
                c.getDatabaseName(), c.getUsername(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
