package nl2sql.nl2sql.service;

import nl2sql.nl2sql.connector.*;
import nl2sql.nl2sql.dto.connection.*;
import nl2sql.nl2sql.dto.schema.SchemaResponse;
import nl2sql.nl2sql.model.*;
import nl2sql.nl2sql.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@Service
public class ConnectionService {
    private final DatabaseConnectionRepository repository;
    private final AppUserRepository users;
    private final DatabaseConnectorFactory factory;
    private final CredentialEncryptionService encryption;
    private final ActivityLogService activity;
    public ConnectionService(DatabaseConnectionRepository repository, AppUserRepository users, DatabaseConnectorFactory factory, CredentialEncryptionService encryption, ActivityLogService activity) {
        this.repository = repository; this.users = users; this.factory = factory; this.encryption = encryption; this.activity = activity;
    }
    public List<DatabaseConnectionResponse> list(AppUser user) { return repository.findAllByOwnerIdOrderByUpdatedAtDesc(user.getId()).stream().map(DatabaseConnectionResponse::from).toList(); }
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public DatabaseConnectionResponse save(AppUser user, DatabaseConnectionRequest request) {
        DatabaseConnection c = new DatabaseConnection(); c.setOwner(user); apply(c, request); DatabaseConnection saved = repository.save(c); activity.record(user, "CONNECTION_CREATED", "SUCCESS", saved.getName()); return DatabaseConnectionResponse.from(saved);
    }
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public DatabaseConnectionResponse update(AppUser user, Long id, DatabaseConnectionRequest request) {
        DatabaseConnection c = owned(user, id); apply(c, request); DatabaseConnection saved = repository.save(c); activity.record(user, "CONNECTION_UPDATED", "SUCCESS", saved.getName()); return DatabaseConnectionResponse.from(saved);
    }
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public void delete(AppUser user, Long id) { repository.delete(owned(user, id)); activity.record(user, "CONNECTION_DELETED", "SUCCESS", String.valueOf(id)); }
    @PreAuthorize("hasAnyRole('ADMIN','ANALYST')") public void test(DatabaseConnectionRequest request) throws Exception { factory.forConnection(spec(request)).testConnection(spec(request)); }
    public SchemaResponse schema(AppUser user, Long id) throws Exception { DatabaseConnection c = owned(user, id); return factory.forConnection(spec(c)).discoverSchema(spec(c)); }
    public ConnectionSpec spec(AppUser user, Long id) { return spec(owned(user, id)); }
    public List<java.util.Map<String, Object>> execute(AppUser user, Long id, String query) throws Exception {
        ConnectionSpec connectionSpec = spec(user, id);
        return factory.forConnection(connectionSpec).executeQuery(connectionSpec, query);
    }
    public List<java.util.Map<String, Object>> explain(AppUser user, Long id, String query) throws Exception {
        ConnectionSpec connectionSpec = spec(user, id);
        return factory.forConnection(connectionSpec).explainQuery(connectionSpec, query);
    }
    public String schemaSummary(AppUser user, Long id) throws Exception {
        SchemaResponse response = schema(user, id);
        StringBuilder summary = new StringBuilder();
        response.tables().forEach(table -> {
            summary.append("TABLE: ").append(table.name()).append("\n");
            table.columns().forEach(column -> summary.append("  - ").append(column.name()).append(" ").append(column.dataType()).append(column.primaryKey() ? " PRIMARY KEY" : "").append("\n"));
            table.relationships().forEach(rel -> summary.append("  - FK ").append(rel.column()).append(" -> ").append(rel.referencedTable()).append(".").append(rel.referencedColumn()).append("\n"));
        });
        return summary.toString().trim();
    }
    public ConnectionSpec spec(DatabaseConnectionRequest r) { return new ConnectionSpec(DatabaseType.from(r.dbType()), r.host(), r.port(), r.database(), r.username(), r.password()); }
    private ConnectionSpec spec(DatabaseConnection c) { return new ConnectionSpec(c.getDbType(), c.getHost(), c.getPort(), c.getDatabaseName(), c.getUsername(), encryption.decrypt(c.getEncryptedPassword())); }
    private DatabaseConnection owned(AppUser user, Long id) { return repository.findByIdAndOwnerId(id, user.getId()).orElseThrow(() -> new IllegalArgumentException("Database connection not found")); }
    private void apply(DatabaseConnection c, DatabaseConnectionRequest r) {
        c.setName(r.name()); c.setDbType(DatabaseType.from(r.dbType())); c.setHost(r.host()); c.setPort(r.port()); c.setDatabaseName(r.database()); c.setUsername(r.username());
        if (c.getEncryptedPassword() == null || (r.password() != null && !r.password().isBlank())) c.setEncryptedPassword(encryption.encrypt(r.password()));
    }
}
