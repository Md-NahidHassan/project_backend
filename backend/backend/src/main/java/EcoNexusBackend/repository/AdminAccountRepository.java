package EcoNexusBackend.repository;

import EcoNexusBackend.model.AdminAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AdminAccountRepository extends JpaRepository<AdminAccount, Long> {
    // This helps to find the admin by email during login
    Optional<AdminAccount> findByEmail(String email);

    // Checks if the email is already registered
    boolean existsByEmail(String email);
}