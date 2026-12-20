package nl2sql.nl2sql.repository;

import nl2sql.nl2sql.model.DatabaseConnection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DatabaseConnectionRepository extends JpaRepository<DatabaseConnection, Long> {
    long countByOwnerId(Long ownerId);
    List<DatabaseConnection> findAllByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
    Optional<DatabaseConnection> findByIdAndOwnerId(Long id, Long ownerId);
}
