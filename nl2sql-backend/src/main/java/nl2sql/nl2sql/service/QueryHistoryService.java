package nl2sql.nl2sql.service;
import nl2sql.nl2sql.dto.history.*; import nl2sql.nl2sql.model.*; import nl2sql.nl2sql.repository.*; import org.springframework.stereotype.Service; import java.util.*;
@Service public class QueryHistoryService {
 /** SQL that was generated but never run; excluded from execution statistics. */
 public static final String GENERATED = "GENERATED";
 private final QueryHistoryRepository history; private final DatabaseConnectionRepository connections; private final ActivityLogService activity;
 public QueryHistoryService(QueryHistoryRepository history, DatabaseConnectionRepository connections, ActivityLogService activity){this.history=history;this.connections=connections;this.activity=activity;}
 public QueryHistory save(AppUser user, Long connectionId, String prompt, String sql, String status, long duration, int rows){QueryHistory q=new QueryHistory();q.setUser(user);if(connectionId!=null)q.setConnection(connections.findByIdAndOwnerId(connectionId,user.getId()).orElse(null));q.setNaturalLanguagePrompt(prompt);q.setGeneratedSql(sql);q.setExecutionStatus(status);q.setExecutionDurationMs(duration);q.setRowCount(rows);return history.save(q);}
 public List<QueryHistoryResponse> list(AppUser u,String term,boolean bookmarked){List<QueryHistory> items=term==null||term.isBlank()? (bookmarked?history.findTop100ByUserIdAndBookmarkedTrueOrderByCreatedAtDesc(u.getId()):history.findTop100ByUserIdOrderByCreatedAtDesc(u.getId())):history.search(u.getId(),term);return items.stream().map(QueryHistoryResponse::from).toList();}
 public QueryHistoryResponse bookmark(AppUser u,Long id,boolean value){QueryHistory q=history.findByIdAndUserId(id,u.getId()).orElseThrow(()->new IllegalArgumentException("Query history not found"));q.setBookmarked(value);activity.record(u,"QUERY_BOOKMARKED","SUCCESS",String.valueOf(id));return QueryHistoryResponse.from(history.save(q));}
 public void delete(AppUser u,Long id){history.delete(history.findByIdAndUserId(id,u.getId()).orElseThrow(()->new IllegalArgumentException("Query history not found")));activity.record(u,"QUERY_HISTORY_DELETED","SUCCESS",String.valueOf(id));}
}
