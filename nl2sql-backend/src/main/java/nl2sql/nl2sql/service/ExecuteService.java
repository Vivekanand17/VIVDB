package nl2sql.nl2sql.service;

import nl2sql.nl2sql.dto.ExecuteRequest;
import nl2sql.nl2sql.dto.ExecuteResponse;
import nl2sql.nl2sql.model.DatabaseType;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.connector.ConnectionSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;

@Service
public class ExecuteService {

    private static final Logger log = LoggerFactory.getLogger(ExecuteService.class);

    @Autowired
    private DatabaseService dbConnectionService;
    @Autowired
    private ConnectionService connectionService;
    @Autowired
    private QueryHistoryService queryHistoryService;
    @Autowired
    private ActivityLogService activityLogService;

    public ExecuteResponse executeQuery(ExecuteRequest req) {
        return executeQuery(req, null);
    }

    public ExecuteResponse executeQuery(ExecuteRequest req, AppUser user) {
        long started = System.currentTimeMillis();
        if (req.connectionId() != null) {
            if (user == null) return new ExecuteResponse(false, "An authenticated saved connection is required.", List.of());
            List<Map<String, Object>> result = List.of();
            boolean ok = false;
            String outcome;
            try {
                String sql = req.sql().trim();
                if (sql.toLowerCase().startsWith("select")) {
                    result = connectionService.execute(user, req.connectionId(), sql);
                    ok = true;
                    outcome = "Query executed successfully.";
                } else {
                    outcome = "Saved connections allow read-only SELECT queries in this mode.";
                }
            } catch (Exception e) {
                outcome = safeMessage(e);
            }
            recordExecution(user, req, ok, started, result.size());
            return new ExecuteResponse(ok, outcome, result);
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        boolean success = false;
        String message = "";

        try (Connection conn = dbConnectionService.getConnection(
                DatabaseType.from(req.dbType()),
                req.host(),
                req.port(),
                req.database(),
                req.username(),
                req.password());
             Statement stmt = conn.createStatement()) {

            String sql = req.sql().trim();
            String queryType = req.queryType() != null ? req.queryType().toLowerCase() : "";

            // ✅ Auto-detect SELECT if SQL starts with it
            if (sql.toLowerCase().startsWith("select")) {
                queryType = "select";
            }

            switch (queryType) {
                case "select":
                    try (ResultSet rs = stmt.executeQuery(sql)) {
                        ResultSetMetaData meta = rs.getMetaData();
                        int colCount = meta.getColumnCount();

                        while (rs.next()) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            for (int i = 1; i <= colCount; i++) {
                                row.put(meta.getColumnLabel(i), rs.getObject(i));
                            }
                            rows.add(row);
                        }
                        message = "SELECT query executed successfully.";
                        success = true;
                    }
                    break;

                case "insert":
                case "update":
                case "delete":
                case "create":
                case "alter":
                case "drop":
                    int affected = stmt.executeUpdate(sql);
                    success = true;
                    message = queryType.toUpperCase() + " query executed successfully. Rows affected: " + affected;
                    break;

                default:
                    message = "Unsupported or unrecognized query type: " + queryType;
            }

        } catch (SQLException e) {
            message = safeMessage(e);
        } catch (Exception e) {
            message = "Error: " + e.getMessage();
        }

        recordExecution(user, req, success, started, rows.size());
        return new ExecuteResponse(success, message, rows);
    }

    /** Records every attempt exactly once. The query has already run, so a logging failure must not hide its result. */
    private void recordExecution(AppUser user, ExecuteRequest req, boolean success, long started, int rowCount) {
        String status = success ? "SUCCESS" : "FAILED";
        try {
            if (user != null) queryHistoryService.save(user, req.connectionId(), req.naturalLanguagePrompt(), req.sql(), status, System.currentTimeMillis() - started, rowCount);
        } catch (RuntimeException e) {
            log.error("Could not save query history", e);
        }
        try {
            activityLogService.record(user, "QUERY_EXECUTED", status, null);
        } catch (RuntimeException e) {
            log.error("Could not record query activity", e);
        }
    }

    private String safeMessage(Exception e) {
        String message = e.getMessage() == null ? "Database operation failed" : e.getMessage();
        return message.length() > 500 ? message.substring(0, 500) : message;
    }
}
