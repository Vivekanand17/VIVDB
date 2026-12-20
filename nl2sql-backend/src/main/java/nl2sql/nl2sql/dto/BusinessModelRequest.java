package nl2sql.nl2sql.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BusinessModelRequest(@NotBlank @Size(max = 5000) String modelName) {}
