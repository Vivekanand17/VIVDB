package nl2sql.nl2sql.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "chats")
public class Chat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "project_id") private Project project;
    @Column(nullable = false, length = 200) private String title;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @PrePersist void create() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void update() { updatedAt = Instant.now(); }
    public Long getId() { return id; } public AppUser getUser() { return user; } public void setUser(AppUser user) { this.user = user; }
    public Project getProject() { return project; } public void setProject(Project project) { this.project = project; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; }
}
