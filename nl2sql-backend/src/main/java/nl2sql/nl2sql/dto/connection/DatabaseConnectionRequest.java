package nl2sql.nl2sql.dto.connection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DatabaseConnectionRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 20) String dbType,
        @NotBlank @Size(max = 255) String host,
        @NotBlank @Size(max = 10) String port,
        @NotBlank @Size(max = 255) String database,
        @NotBlank @Size(max = 255) String username,
        @Size(max = 500) String password
) {}
