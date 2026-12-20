package nl2sql.nl2sql.model;

public enum DatabaseType {
    MYSQL, POSTGRESQL, MONGODB, SQLITE;

    public static DatabaseType from(String value) {
        if (value == null || value.isBlank()) return MYSQL;
        return switch (value.trim().toUpperCase().replace('-', '_')) {
            case "POSTGRES", "POSTGRESQL" -> POSTGRESQL;
            case "MONGO", "MONGODB" -> MONGODB;
            case "SQLITE" -> SQLITE;
            case "MYSQL" -> MYSQL;
            default -> throw new IllegalArgumentException("Unsupported database type: " + value);
        };
    }
}
