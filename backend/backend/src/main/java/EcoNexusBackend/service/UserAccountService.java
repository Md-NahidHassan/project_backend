package EcoNexusBackend.service;

import EcoNexusBackend.model.UserAccount;
import EcoNexusBackend.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserAccountService {

    @Autowired
    private UserAccountRepository userRepository;

    /**
     * Creating BCryptPasswordEncoder directly to avoid dependency on SecurityConfig bean.
     */
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // -- User Registration Logic --
    public UserAccount registerUser(UserAccount newUser) {
        if (userRepository.existsByEmail(newUser.getEmail())) {
            throw new RuntimeException("User with this Email already exists!");
        }

        // Hashing password before saving to Database
        String hashedPassword = passwordEncoder.encode(newUser.getPassword());
        newUser.setPassword(hashedPassword);

        if (newUser.getRole() == null || newUser.getRole().isEmpty()) {
            newUser.setRole("ROLE_USER");
        }

        return userRepository.save(newUser);
    }

    // -- User Login Logic --
    public UserAccount authenticateUser(String email, String rawPassword) {
        Optional<UserAccount> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            UserAccount user = userOpt.get();
            // Matching raw password with hashed password
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {
                return user;
            }
        }
        throw new RuntimeException("Invalid credentials!");
    }

    // -- Forget Password Logic --
    public void updatePassword(String email, String newRawPassword) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with this email!"));

        user.setPassword(passwordEncoder.encode(newRawPassword)); // password hash saved
        userRepository.save(user);
    }

    // -- NEW: Admin Management Logic (Get All Users) --
    public List<UserAccount> getAllUsers() {
        return userRepository.findAll();
    }

    // -- NEW: Admin Management Logic (Block/Unblock User) --
    public UserAccount updateStatus(Long id, String status) {
        UserAccount user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(status);
        return userRepository.save(user);
    }
    // -- NEW: Change Password Logic (Verifies old password securely with BCrypt) --
    public void changePassword(String email, String currentPassword, String newPassword) {
        UserAccount user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // 1. Verify if the current password provided matches the hashed password in the database
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Incorrect current password!");
        }

        // 2. Hash the new password and save it
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // -- NEW: Update Profile Logic --
    public UserAccount updateProfile(String currentEmail, String fullName, String newEmail, String profileImageUrl, String currentPassword, String newPassword) {
        UserAccount user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // Verify password if changing it
        if (newPassword != null && !newPassword.isEmpty()) {
            if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
                throw new RuntimeException("Incorrect current password!");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        user.setFullName(fullName);
        user.setProfileImageUrl(profileImageUrl);

        if (newEmail != null && !newEmail.isEmpty() && !newEmail.equals(currentEmail)) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new RuntimeException("Email already taken!");
            }
            user.setEmail(newEmail);
        }

        return userRepository.save(user);
    }
}