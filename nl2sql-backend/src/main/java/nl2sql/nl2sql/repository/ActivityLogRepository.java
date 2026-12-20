package nl2sql.nl2sql.repository;
import nl2sql.nl2sql.model.ActivityLog; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> { List<ActivityLog> findTop100ByUserIdOrderByCreatedAtDesc(Long userId); }
