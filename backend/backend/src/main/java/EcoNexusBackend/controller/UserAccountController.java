package EcoNexusBackend.controller;

import EcoNexusBackend.model.UserAccount;
import EcoNexusBackend.service.UserAccountService;
import EcoNexusBackend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000") // Allowing Next.js frontend to access these APIs
public class UserAccountController {

    @Autowired
    private UserAccountService userService;

    @Autowired
    private EmailService emailService;

    // In-memory cache for OTPs: Email -> {OTP, ExpiryTimeInMillis}
    private ConcurrentHashMap<String, OtpDetails> otpCache = new ConcurrentHashMap<>();

    // Helper class for OTP
    static class OtpDetails {
        String otp;
        long expiryTime;
        OtpDetails(String otp, long expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
    }

    /**
     * Test endpoint to verify if the Auth API is up and running.
     */
    @GetMapping("/status")
    public String status() {
        return "Auth API is running successfully.";
    }

    /**
     * 1. SIGNUP / REGISTRATION Endpoint
     * Receives user data and registers a new account.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody UserAccount userRequest) {
        try {
            UserAccount savedUser = userService.registerUser(userRequest);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * 2. LOGIN Endpoint
     * Authenticates user credentials and returns user details.
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        try {
            UserAccount authenticatedUser = userService.authenticateUser(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
            );

            // Hide the hashed password in the response for security reasons
            authenticatedUser.setPassword(null);

            return new ResponseEntity<>(authenticatedUser, HttpStatus.OK);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid email or password");
            return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
        }
    }

    /**
     * 3. FORGOT PASSWORD Endpoint
     * Generates OTP, saves to cache for 5 mins, and sends via email.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        try {
            // First verify user exists (updatePassword throws if not, but we just want to check without updating)
            // A simple hack: We can try to catch the exception or we can just send the OTP anyway for privacy.
            // But since this is a student project, let's just generate and send.
            
            // Generate 6-digit OTP
            String otp = String.format("%06d", new Random().nextInt(999999));
            
            // Cache OTP for 5 minutes
            otpCache.put(email, new OtpDetails(otp, System.currentTimeMillis() + 5 * 60 * 1000));
            
            // Send email
            emailService.sendOtpEmail(email, otp);
            
            return ResponseEntity.ok(Map.of("message", "OTP sent successfully to your email."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 3.5 RESET PASSWORD Endpoint
     * Verifies OTP and updates password.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        OtpDetails details = otpCache.get(email);
        if (details == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "No OTP generated or OTP expired."));
        }

        if (System.currentTimeMillis() > details.expiryTime) {
            otpCache.remove(email);
            return ResponseEntity.badRequest().body(Map.of("error", "OTP has expired."));
        }

        if (!details.otp.equals(otp)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid OTP."));
        }

        try {
            // Update password
            userService.updatePassword(email, newPassword);
            // Clear OTP after successful reset
            otpCache.remove(email);
            return ResponseEntity.ok(Map.of("message", "Password reset successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 4. UPDATE PASSWORD Endpoint (For authenticated users changing their password)
     * Matches the changePassword service method you added.
     */
    @PostMapping("/update-password")
    public ResponseEntity<?> updatePassword(@RequestBody Map<String, String> request) {
        try {
            userService.changePassword(
                    request.get("email"),
                    request.get("currentPassword"),
                    request.get("newPassword")
            );
            return ResponseEntity.ok(Map.of("message", "Password updated successfully!"));
        } catch (RuntimeException e) {
            // Return 401 Unauthorized if the old password doesn't match
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Helper DTO (Data Transfer Object) to map Login JSON request body.
     */
    static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}