package nl2sql.nl2sql.dto.activity;
import nl2sql.nl2sql.model.ActivityLog; import java.time.Instant;
public record ActivityResponse(Long id, String action, String status, String details, Instant createdAt) { public static ActivityResponse from(ActivityLog a) { return new ActivityResponse(a.getId(), a.getAction(), a.getStatus(), a.getDetails(), a.getCreatedAt()); } }
