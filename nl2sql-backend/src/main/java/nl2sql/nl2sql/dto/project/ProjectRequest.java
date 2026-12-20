package nl2sql.nl2sql.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(@NotBlank @Size(max = 160) String name, @Size(max = 1000) String description) {}
