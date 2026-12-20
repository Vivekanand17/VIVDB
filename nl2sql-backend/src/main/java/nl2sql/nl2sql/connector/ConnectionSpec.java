package nl2sql.nl2sql.connector;

import nl2sql.nl2sql.model.DatabaseType;

public record ConnectionSpec(DatabaseType type, String host, String port, String database, String username, String password) {}
