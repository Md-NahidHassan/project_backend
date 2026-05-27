package EcoNexusBackend.controller;

import EcoNexusBackend.model.PublicResource;
import EcoNexusBackend.service.PublicResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public-resources")
@CrossOrigin(origins = "*")
public class PublicResourceController {

    @Autowired
    private PublicResourceService service;

    // Post a new public resource (user submission)
    @PostMapping("/post")
    public ResponseEntity<PublicResource> create(@RequestBody PublicResource resource) {
        return ResponseEntity.ok(service.save(resource));
    }

    // Get ALL resources: Pending + Approved + Rejected (used by frontend & admin)
    @GetMapping("/all")
    public List<PublicResource> getAll() {
        return service.getAll();
    }

    // Get only APPROVED resources (public marketplace feed)
    @GetMapping("/approved")
    public List<PublicResource> getApproved() {
        return service.getAllApproved();
    }

    // Get only PENDING resources (admin review queue)
    @GetMapping("/pending")
    public List<PublicResource> getPending() {
        return service.getAllPending();
    }

    // Get a single resource by ID
    @GetMapping("/{id}")
    public ResponseEntity<PublicResource> getById(@PathVariable Long id) {
        PublicResource res = service.getById(id);
        if (res != null) return ResponseEntity.ok(res);
        return ResponseEntity.notFound().build();
    }

    // Admin: Update status (Approved / Rejected / Pending)
    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestParam String status) {
        PublicResource res = service.getById(id);
        if (res != null) {
            res.setStatus(status);
            service.save(res);
            return ResponseEntity.ok("Status updated to: " + status);
        }
        return ResponseEntity.badRequest().body("Resource not found");
    }

    // Admin: Legacy approve endpoint (kept for backward compatibility)
    @PutMapping("/approve/{id}")
    public ResponseEntity<String> approve(@PathVariable Long id) {
        PublicResource res = service.getById(id);
        if (res != null) {
            res.setStatus("Approved");
            service.save(res);
            return ResponseEntity.ok("Resource Approved Successfully!");
        }
        return ResponseEntity.badRequest().body("Resource Not Found");
    }

    // Delete a resource
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}