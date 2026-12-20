package nl2sql.nl2sql.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExecuteRequest(
        Long connectionId,
        @Size(max = 2000) String naturalLanguagePrompt,
        @Size(max = 20) String dbType,
        @NotBlank @Size(max = 255) String host,
        @NotBlank @Size(max = 10) String port,
        @NotBlank @Size(max = 255) String database,
        @NotBlank @Size(max = 255) String username,
        @Size(max = 500) String password,
        @NotBlank @Size(max = 20000) String sql,
        @Size(max = 20) String queryType
)
{}
