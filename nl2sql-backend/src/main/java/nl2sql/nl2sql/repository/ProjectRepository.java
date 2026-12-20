package nl2sql.nl2sql.repository;

import nl2sql.nl2sql.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    long countByOwnerId(Long ownerId);
    List<Project> findAllByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
}
