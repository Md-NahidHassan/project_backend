package EcoNexusBackend.service;

import EcoNexusBackend.model.AdminAccount;
import EcoNexusBackend.repository.AdminAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminAccountService {

    @Autowired
    private AdminAccountRepository adminRepository;

    public AdminAccount registerAdmin(AdminAccount admin, String adminKey) {
        if (!"UIU-ADMIN-2024".equals(adminKey)) {
            throw new RuntimeException("Error: Invalid Admin Secret Key!");
        }
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new RuntimeException("Error: Email already exists!");
        }
        admin.setRole("ROLE_ADMIN");
        return adminRepository.save(admin);
    }

    public AdminAccount loginAdmin(String email, String password) {
        AdminAccount admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: User not found with this email!"));

        if (admin.getPassword().equals(password)) {
            return admin;
        } else {
            throw new RuntimeException("Error: Incorrect password!");
        }
    }
}