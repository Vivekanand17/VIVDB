package nl2sql.nl2sql.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "activity_logs")
public class ActivityLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id") private AppUser user;
    @Column(nullable = false, length = 80) private String action;
    @Column(nullable = false, length = 24) private String status;
    @Column(name = "ip_address", length = 64) private String ipAddress;
    @Column(length = 500) private String details;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }
    public Long getId() { return id; } public AppUser getUser() { return user; } public void setUser(AppUser user) { this.user = user; }
    public String getAction() { return action; } public void setAction(String value) { action = value; }
    public String getStatus() { return status; } public void setStatus(String value) { status = value; }
    public String getIpAddress() { return ipAddress; } public void setIpAddress(String value) { ipAddress = value; }
    public String getDetails() { return details; } public void setDetails(String value) { details = value; }
    public Instant getCreatedAt() { return createdAt; }
}
