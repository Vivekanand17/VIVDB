package nl2sql.nl2sql.dto.chat;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size;
public record MessageRequest(@NotBlank @Size(max=20) String role, @NotBlank @Size(max=20000) String content) {}
