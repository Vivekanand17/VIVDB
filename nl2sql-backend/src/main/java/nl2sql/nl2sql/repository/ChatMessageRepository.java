package nl2sql.nl2sql.repository;
import nl2sql.nl2sql.model.ChatMessage; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> { List<ChatMessage> findAllByChatIdOrderByCreatedAtAsc(Long chatId); }
