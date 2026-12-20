package nl2sql.nl2sql.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import java.time.Instant;

@Entity @Table(name = "chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "chat_id", nullable = false) private Chat chat;
    @Column(nullable = false, length = 20) private String role;
    @JdbcTypeCode(org.hibernate.type.SqlTypes.LONGVARCHAR) @Column(nullable = false, columnDefinition = "TEXT") private String content;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void create() { createdAt = Instant.now(); }
    public Long getId() { return id; } public Chat getChat() { return chat; } public void setChat(Chat chat) { this.chat = chat; }
    public String getRole() { return role; } public void setRole(String role) { this.role = role; }
    public String getContent() { return content; } public void setContent(String content) { this.content = content; }
    public Instant getCreatedAt() { return createdAt; }
}
