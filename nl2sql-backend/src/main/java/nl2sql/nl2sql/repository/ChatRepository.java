package nl2sql.nl2sql.repository;
import nl2sql.nl2sql.model.Chat; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ChatRepository extends JpaRepository<Chat, Long> { List<Chat> findAllByUserIdOrderByUpdatedAtDesc(Long userId); Optional<Chat> findByIdAndUserId(Long id, Long userId); long countByUserId(Long userId); }
