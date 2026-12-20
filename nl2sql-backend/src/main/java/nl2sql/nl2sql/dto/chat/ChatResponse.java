package nl2sql.nl2sql.dto.chat;
import nl2sql.nl2sql.model.*; import java.time.Instant; import java.util.List;
public record ChatResponse(Long id, String title, Long projectId, Instant createdAt, Instant updatedAt, List<MessageResponse> messages) {
 public static ChatResponse from(Chat c, List<MessageResponse> messages) { return new ChatResponse(c.getId(), c.getTitle(), c.getProject() == null ? null : c.getProject().getId(), c.getCreatedAt(), c.getUpdatedAt(), messages); }
 public record MessageResponse(Long id, String role, String content, Instant createdAt) { public static MessageResponse from(ChatMessage m) { return new MessageResponse(m.getId(), m.getRole(), m.getContent(), m.getCreatedAt()); } }
}
