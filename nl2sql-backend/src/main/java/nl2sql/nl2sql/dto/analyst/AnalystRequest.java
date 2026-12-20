package nl2sql.nl2sql.dto.analyst;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Size;
public record AnalystRequest(@NotNull Long connectionId, @NotBlank @Size(max=2000) String question) {}
