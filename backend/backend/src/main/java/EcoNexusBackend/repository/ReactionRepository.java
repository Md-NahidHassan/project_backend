package EcoNexusBackend.repository;

import EcoNexusBackend.model.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ReactionRepository extends JpaRepository<Reaction, Long> {
    Optional<Reaction> findByResourceIdAndResourceTypeAndUserEmail(Long resourceId, String resourceType, String userEmail);
}
