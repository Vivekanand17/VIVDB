package nl2sql.nl2sql.dto.history;
import nl2sql.nl2sql.model.QueryHistory; import java.time.Instant;
public record QueryHistoryResponse(Long id, Long connectionId, String prompt, String sql, String status, long durationMs, int rowCount, boolean bookmarked, Instant createdAt) {
 public static QueryHistoryResponse from(QueryHistory q) { return new QueryHistoryResponse(q.getId(), q.getConnection() == null ? null : q.getConnection().getId(), q.getNaturalLanguagePrompt(), q.getGeneratedSql(), q.getExecutionStatus(), q.getExecutionDurationMs(), q.getRowCount(), q.isBookmarked(), q.getCreatedAt()); }
}
