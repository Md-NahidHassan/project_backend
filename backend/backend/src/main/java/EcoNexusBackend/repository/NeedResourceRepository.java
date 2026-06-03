package EcoNexusBackend.repository;

import EcoNexusBackend.model.NeedResourceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NeedResourceRepository extends JpaRepository<NeedResourceRequest, Long> {
    List<NeedResourceRequest> findAllByOrderByCreatedAtDesc();
}
