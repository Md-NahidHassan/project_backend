package EcoNexusBackend.repository;

import EcoNexusBackend.model.PublicResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PublicResourceRepository extends JpaRepository<PublicResource, Long> {
    // Fetch only resources that have been approved by the admin
    List<PublicResource> findByStatus(String status);

    // Fetch resources posted by a specific user
    List<PublicResource> findByUserEmail(String email);
}