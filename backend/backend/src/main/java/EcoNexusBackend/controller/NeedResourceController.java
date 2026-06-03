package EcoNexusBackend.controller;

import EcoNexusBackend.model.NeedResourceRequest;
import EcoNexusBackend.service.NeedResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/need-resource")
@CrossOrigin(origins = "*")
public class NeedResourceController {

    @Autowired
    private NeedResourceService service;

    @PostMapping
    public ResponseEntity<NeedResourceRequest> createRequest(@RequestBody NeedResourceRequest request) {
        return ResponseEntity.ok(service.createRequest(request));
    }

    @GetMapping
    public ResponseEntity<List<NeedResourceRequest>> getAllRequests() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NeedResourceRequest> getRequestById(@PathVariable Long id) {
        return service.getRequestById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NeedResourceRequest> updateRequest(@PathVariable Long id, @RequestBody NeedResourceRequest request) {
        try {
            return ResponseEntity.ok(service.updateRequest(id, request));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        service.deleteRequest(id);
        return ResponseEntity.ok().build();
    }
}
