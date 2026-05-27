package EcoNexusBackend.repository;

import EcoNexusBackend.model.BroadcastHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BroadcastHistoryRepository extends JpaRepository<BroadcastHistory, Long> {
}