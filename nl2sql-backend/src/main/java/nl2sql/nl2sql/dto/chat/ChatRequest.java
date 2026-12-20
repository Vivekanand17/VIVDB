package nl2sql.nl2sql.dto.chat;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size;
public record ChatRequest(@NotBlank @Size(max=200) String title, Long projectId) {}
