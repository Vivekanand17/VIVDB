package nl2sql.nl2sql.service;

import nl2sql.nl2sql.dto.ExecuteRequest;
import nl2sql.nl2sql.dto.ExecuteResponse;
import nl2sql.nl2sql.model.DatabaseType;
import nl2sql.nl2sql.model.AppUser;
import nl2sql.nl2sql.connector.ConnectionSpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;

@Service
public class ExecuteService {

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
            try {
                String sql = req.sql().trim();
                if (!sql.toLowerCase().startsWith("select")) return new ExecuteResponse(false, "Saved connections allow read-only SELECT queries in this mode.", List.of());
                List<Map<String, Object>> result = connectionService.execute(user, req.connectionId(), sql);
                if (user != null) queryHistoryService.save(user, req.connectionId(), req.naturalLanguagePrompt(), sql, "SUCCESS", System.currentTimeMillis() - started, result.size());
                activityLogService.record(user, "QUERY_EXECUTED", "SUCCESS", null);
                return new ExecuteResponse(true, "Query executed successfully.", result);
            } catch (Exception e) {
                if (user != null) queryHistoryService.save(user, req.connectionId(), req.naturalLanguagePrompt(), req.sql(), "FAILED", System.currentTimeMillis() - started, 0);
                activityLogService.record(user, "QUERY_EXECUTED", "FAILED", null);
                return new ExecuteResponse(false, safeMessage(e), List.of());
            }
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

        if (user != null) queryHistoryService.save(user, req.connectionId(), req.naturalLanguagePrompt(), req.sql(), success ? "SUCCESS" : "FAILED", System.currentTimeMillis() - started, rows.size());
        activityLogService.record(user, "QUERY_EXECUTED", success ? "SUCCESS" : "FAILED", null);
        return new ExecuteResponse(success, message, rows);
    }

    private String safeMessage(Exception e) {
        String message = e.getMessage() == null ? "Database operation failed" : e.getMessage();
        return message.length() > 500 ? message.substring(0, 500) : message;
    }
}
