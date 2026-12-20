package nl2sql.nl2sql.dto.analytics;
import java.util.List;
public record DashboardResponse(long totalQueries, long successfulQueries, double successRate, double averageDurationMs, long connectedDatabases, long savedProjects, long chats, List<QueryTrend> queryTrend, List<RecentActivity> recentActivity) {
 public record QueryTrend(String date, long total, long successful) {}
 public record RecentActivity(String action, String status, String details, String createdAt) {}
}
