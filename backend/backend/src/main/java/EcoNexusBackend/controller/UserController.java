package EcoNexusBackend.controller;

import EcoNexusBackend.model.UserAccount;
import EcoNexusBackend.service.UserAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserAccountService userService;

    @PutMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> request) {
        try {
            String currentEmail = request.get("currentEmail");
            String fullName = request.get("fullName");
            String newEmail = request.get("email");
            String profileImageUrl = request.get("profileImageUrl");
            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");

            UserAccount updatedUser = userService.updateProfile(currentEmail, fullName, newEmail, profileImageUrl, currentPassword, newPassword);

            // Hide password before returning
            updatedUser.setPassword(null);

            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/profiles")
    public ResponseEntity<?> getAllProfiles() {
        try {
            java.util.List<Map<String, String>> profiles = userService.getAllUsers().stream().map(u -> {
                Map<String, String> map = new java.util.HashMap<>();
                map.put("email", u.getEmail() != null ? u.getEmail() : "");
                map.put("firebaseUid", u.getFirebaseUid() != null ? u.getFirebaseUid() : "");
                map.put("fullName", u.getFullName() != null ? u.getFullName() : "");
                map.put("profileImageUrl", u.getProfileImageUrl() != null ? u.getProfileImageUrl() : "");
                return map;
            }).toList();
            return ResponseEntity.ok(profiles);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
