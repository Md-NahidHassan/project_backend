package EcoNexusBackend.controller;

import EcoNexusBackend.model.AcademicResource;
import EcoNexusBackend.service.AcademicResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;

// Required imports for robust file downloading
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/resources")
// Added exposedHeaders so the frontend can read the file name from the Content-Disposition header
@CrossOrigin(origins = "http://localhost:3000", exposedHeaders = "Content-Disposition")
public class AcademicResourceController {

    @Autowired
    private AcademicResourceService service;

    @GetMapping
    public List<AcademicResource> getAll() {
        return service.getAllResources();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResource> getById(@PathVariable Long id) {
        AcademicResource resource = service.getResourceById(id);
        return resource != null ? ResponseEntity.ok(resource) : ResponseEntity.notFound().build();
    }

    @GetMapping("/user/{username}")
    public List<AcademicResource> getByUser(@PathVariable String username) {
        return service.getResourcesByPoster(username);
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<AcademicResource> createResource(
            @RequestPart("resource") String resourceJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            AcademicResource resource = mapper.readValue(resourceJson, AcademicResource.class);
            return ResponseEntity.ok(service.saveResource(resource, file));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AcademicResource> updateStatus(@PathVariable Long id, @RequestParam String status) {
        AcademicResource updated = service.updateStatus(id, status);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteResource(id);
        return ResponseEntity.ok().build();
    }

    // UPDATED: Robust download method with URL Decoding and UUID stripping
    // The ":.+" prevents Spring Boot from cutting off the file extension
    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            // 1. Decode the filename (translates %20 back to standard spaces)
            String decodedFileName = URLDecoder.decode(fileName, StandardCharsets.UTF_8.name());

            // 2. Define the exact, absolute path to the uploads directory
            Path filePath = Paths.get("uploads/resources/").toAbsolutePath().resolve(decodedFileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            // 3. Ensure the file exists and is readable
            if (resource.exists() && resource.isReadable()) {
                String actualFileName = resource.getFilename();

                // 4. Extract the actual filename by removing the UUID and the first underscore (_)
                if (actualFileName != null && actualFileName.contains("_")) {
                    actualFileName = actualFileName.substring(actualFileName.indexOf("_") + 1);
                }

                // 5. Return the file as a downloadable attachment
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + actualFileName + "\"")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE) // Forces the browser to download rather than open
                        .body(resource);
            } else {
                System.err.println("ERROR: File not found at: " + filePath.toString());
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}