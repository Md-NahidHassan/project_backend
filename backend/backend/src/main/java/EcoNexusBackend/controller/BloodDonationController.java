package EcoNexusBackend.controller;

import EcoNexusBackend.model.BloodDonationRequest;
import EcoNexusBackend.service.BloodDonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blood-donation")
@CrossOrigin(origins = "*")
public class BloodDonationController {

    @Autowired
    private BloodDonationService service;

    @PostMapping
    public ResponseEntity<BloodDonationRequest> create(@RequestBody BloodDonationRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @GetMapping
    public List<BloodDonationRequest> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BloodDonationRequest> getById(@PathVariable Long id) {
        BloodDonationRequest req = service.getById(id);
        return req != null ? ResponseEntity.ok(req) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<BloodDonationRequest> update(
            @PathVariable Long id,
            @RequestBody BloodDonationRequest updated) {
        BloodDonationRequest result = service.update(id, updated);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted successfully");
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<BloodDonationRequest> incrementView(@PathVariable Long id) {
        BloodDonationRequest req = service.incrementView(id);
        return req != null ? ResponseEntity.ok(req) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/react")
    public ResponseEntity<BloodDonationRequest> react(
            @PathVariable Long id,
            @RequestParam String type,
            @RequestParam(defaultValue = "1") int delta) {
        BloodDonationRequest req = service.react(id, type, delta);
        return req != null ? ResponseEntity.ok(req) : ResponseEntity.notFound().build();
    }
}
