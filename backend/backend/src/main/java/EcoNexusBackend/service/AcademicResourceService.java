package EcoNexusBackend.service;

import EcoNexusBackend.model.AcademicResource;
import EcoNexusBackend.model.UserSetting;
import EcoNexusBackend.repository.AcademicResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class AcademicResourceService {

    @Autowired
    private AcademicResourceRepository repository;

    // -- NEW: Inject UserSettingService to handle point rewards --
    @Autowired
    private UserSettingService userSettingService;

    // Fetch all resources from the database
    public List<AcademicResource> getAllResources() {
        return repository.findAll();
    }

    // Fetch resources posted by a specific user
    public List<AcademicResource> getResourcesByPoster(String postedBy) {
        return repository.findByPostedBy(postedBy);
    }

    // Fetch a single resource by its ID
    public AcademicResource getResourceById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Robust file saving & Point Reward logic
    public AcademicResource saveResource(AcademicResource resource, MultipartFile file) {
        if (file != null && !file.isEmpty()) {
            try {
                // 1. Create directory path (Using Absolute Path to avoid pathing errors)
                Path uploadPath = Paths.get("uploads/resources").toAbsolutePath().normalize();
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                    System.out.println("Directory created at: " + uploadPath);
                }

                // 2. Generate a unique file name using the current timestamp
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);

                // 3. Copy the uploaded file to the target directory safely
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("SUCCESS: File saved securely at: " + filePath.toString());

                // 4. Set file metadata to be saved in the database
                resource.setFileName(fileName); // Save the timestamped name so the controller can find it
                resource.setFileType(file.getContentType());
                resource.setFileSize(file.getSize());

                // Create the exact download URL the frontend will hit
                resource.setDownloadUrl("/api/resources/download/" + fileName);

            } catch (IOException e) {
                System.err.println("ERROR: Could not store file. " + e.getMessage());
                throw new RuntimeException("Could not store file securely", e);
            }
        }

        // 5. Save the file metadata and resource entry to the database first
        AcademicResource savedResource = repository.save(resource);

        // 6. -- NEW: Gamification Reward System (Updated with Email) --
        try {
            // Fetch user settings using postedByEmail instead of Name
            if (savedResource.getPostedByEmail() != null && !savedResource.getPostedByEmail().isEmpty()) {
                UserSetting settings = userSettingService.getSettings(savedResource.getPostedByEmail());
                settings.setEcoPoints(settings.getEcoPoints() + 50); // Award 50 points per successful upload
                userSettingService.updateSettings(settings);
                System.out.println("SUCCESS: Awarded 50 EcoPoints to Email: " + savedResource.getPostedByEmail());
            } else {
                System.out.println("WARNING: postedByEmail is null or empty. Cannot award points.");
            }
        } catch (Exception e) {
            System.err.println("WARNING: Could not award EcoPoints. Error: " + e.getMessage());
        }

        return savedResource;
    }


    // Update the approval status of a resource
    public AcademicResource updateStatus(Long id, String status) {
        AcademicResource resource = getResourceById(id);
        if (resource != null) {
            resource.setStatus(status);
            return repository.save(resource);
        }
        return null;
    }

    // Delete a resource from the database
    public void deleteResource(Long id) {
        repository.deleteById(id);
    }
}