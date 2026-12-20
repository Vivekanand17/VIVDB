package nl2sql.nl2sql.service;
import nl2sql.nl2sql.model.*; import nl2sql.nl2sql.repository.ActivityLogRepository; import org.springframework.stereotype.Service; import java.util.*;
@Service public class ActivityLogService {
 private final ActivityLogRepository logs; private final NotificationService notifications; public ActivityLogService(ActivityLogRepository logs, NotificationService notifications) { this.logs = logs; this.notifications = notifications; }
 public void record(AppUser user, String action, String status, String details) { ActivityLog log = new ActivityLog(); log.setUser(user); log.setAction(action); log.setStatus(status); log.setDetails(details == null ? null : details.substring(0, Math.min(500, details.length()))); logs.save(log); if(user!=null) notifications.publish(user.getId(), "activity", action + ": " + status); }
 public List<ActivityLog> list(AppUser user) { return logs.findTop100ByUserIdOrderByCreatedAtDesc(user.getId()); }
}
