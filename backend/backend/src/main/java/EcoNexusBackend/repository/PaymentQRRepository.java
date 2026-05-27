package EcoNexusBackend.repository;

import EcoNexusBackend.model.PaymentQR;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentQRRepository extends JpaRepository<PaymentQR, Long> {
}