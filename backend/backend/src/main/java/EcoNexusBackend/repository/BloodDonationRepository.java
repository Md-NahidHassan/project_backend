package EcoNexusBackend.repository;

import EcoNexusBackend.model.BloodDonationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BloodDonationRepository extends JpaRepository<BloodDonationRequest, Long> {
    List<BloodDonationRequest> findAllByOrderByCreatedAtDesc();
    List<BloodDonationRequest> findByPostedByEmailOrderByCreatedAtDesc(String email);
    List<BloodDonationRequest> findByBloodGroupOrderByCreatedAtDesc(String bloodGroup);
}
