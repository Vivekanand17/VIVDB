package nl2sql.nl2sql.repository;
import nl2sql.nl2sql.model.QueryHistory; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.util.*;
public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
    long countByUserIdAndExecutionStatusNot(Long userId, String status);
    long countByUserIdAndExecutionStatus(Long userId, String status);
    @Query("select coalesce(avg(q.executionDurationMs), 0) from QueryHistory q where q.user.id = :userId and q.executionStatus <> 'GENERATED'")
    Double averageDuration(@Param("userId") Long userId);
    List<QueryHistory> findTop100ByUserIdOrderByCreatedAtDesc(Long userId);
    List<QueryHistory> findTop100ByUserIdAndExecutionStatusNotOrderByCreatedAtDesc(Long userId, String status);
    List<QueryHistory> findTop100ByUserIdAndBookmarkedTrueOrderByCreatedAtDesc(Long userId);
    Optional<QueryHistory> findByIdAndUserId(Long id, Long userId);
    @Query("select q from QueryHistory q where q.user.id = :userId and q.generatedSql like concat('%', :term, '%') order by q.createdAt desc")
    List<QueryHistory> search(@Param("userId") Long userId, @Param("term") String term);
}
