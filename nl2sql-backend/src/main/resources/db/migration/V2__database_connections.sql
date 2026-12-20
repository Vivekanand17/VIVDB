CREATE TABLE database_connections (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    db_type VARCHAR(24) NOT NULL,
    host VARCHAR(255) NOT NULL,
    port VARCHAR(10) NOT NULL,
    database_name VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL,
    encrypted_password TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_database_connections_owner (owner_id),
    CONSTRAINT fk_database_connections_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);
