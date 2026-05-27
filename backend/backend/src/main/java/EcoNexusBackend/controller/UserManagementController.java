package EcoNexusBackend.controller;

import EcoNexusBackend.model.UserAccount;
import EcoNexusBackend.service.UserAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserManagementController {

    @Autowired
    private UserAccountService service;

    /**
     * Fetch all users for the Admin Dashboard
     */
    @GetMapping
    public List<UserAccount> getAllUsers() {
        return service.getAllUsers();
    }

    /**
     * Update user status (e.g., blocking an active user)
     */
    @PutMapping("/{id}/status")
    public UserAccount updateStatus(@PathVariable Long id, @RequestParam String status) {
        return service.updateStatus(id, status);
    }
}