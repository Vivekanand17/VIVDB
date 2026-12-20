package nl2sql.nl2sql.dto.analyst;
import java.util.*;
public record AnalystResponse(String question, String sql, String explanation, List<Map<String,Object>> rows, String chartType, List<String> insights, List<String> recommendations, List<Map<String,Object>> executionPlan) {}
