package EcoNexusBackend.repository;

import EcoNexusBackend.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /**
     * Finds a user by their email address. 
     * Useful for authentication/login processes.
     */
    Optional<UserAccount> findByEmail(String email);

    /**
     * Checks if a user already exists with the given email.
     * Used during registration to prevent duplicate accounts.
     */
    boolean existsByEmail(String email);
}