package EcoNexusBackend.repository;

import EcoNexusBackend.model.AcademicResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AcademicResourceRepository extends JpaRepository<AcademicResource, Long> {
    List<AcademicResource> findByPostedBy(String postedBy);
    List<AcademicResource> findByStatus(String status);
}