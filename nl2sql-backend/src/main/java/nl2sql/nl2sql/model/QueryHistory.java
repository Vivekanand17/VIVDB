package nl2sql.nl2sql.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import java.time.Instant;

@Entity @Table(name = "query_history")
public class QueryHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "project_id") private Project project;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "connection_id") private DatabaseConnection connection;
    @Column(name = "natural_language_prompt", length = 2000) private String naturalLanguagePrompt;
    @JdbcTypeCode(org.hibernate.type.SqlTypes.LONGVARCHAR) @Column(name = "generated_sql", nullable = false, columnDefinition = "TEXT") private String generatedSql;
    @Column(name = "execution_status", nullable = false, length = 24) private String executionStatus;
    @Column(name = "execution_duration_ms", nullable = false) private long executionDurationMs;
    @Column(name = "row_count", nullable = false) private int rowCount;
    @Column(nullable = false) private boolean bookmarked;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }
    public Long getId() { return id; } public AppUser getUser() { return user; } public void setUser(AppUser user) { this.user = user; }
    public void setProject(Project project) { this.project = project; } public void setConnection(DatabaseConnection connection) { this.connection = connection; }
    public DatabaseConnection getConnection() { return connection; }
    public void setNaturalLanguagePrompt(String value) { naturalLanguagePrompt = value; } public void setGeneratedSql(String value) { generatedSql = value; }
    public void setExecutionStatus(String value) { executionStatus = value; } public void setExecutionDurationMs(long value) { executionDurationMs = value; }
    public void setRowCount(int value) { rowCount = value; } public boolean isBookmarked() { return bookmarked; } public void setBookmarked(boolean value) { bookmarked = value; }
    public String getNaturalLanguagePrompt() { return naturalLanguagePrompt; } public String getGeneratedSql() { return generatedSql; }
    public String getExecutionStatus() { return executionStatus; } public long getExecutionDurationMs() { return executionDurationMs; } public int getRowCount() { return rowCount; } public Instant getCreatedAt() { return createdAt; }
}
