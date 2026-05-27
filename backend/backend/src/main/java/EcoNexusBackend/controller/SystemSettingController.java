package EcoNexusBackend.controller;

import EcoNexusBackend.model.SystemSetting;
import EcoNexusBackend.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/system")
@CrossOrigin(origins = "http://localhost:3000")
public class SystemSettingController {

    @Autowired
    private SystemSettingRepository repository;

    @GetMapping("/{key}")
    public ResponseEntity<String> getSetting(@PathVariable String key) {
        return repository.findById(key)
                .map(s -> ResponseEntity.ok(s.getValue()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{key}")
    public ResponseEntity<String> saveSetting(@PathVariable String key, @RequestBody String value) {
        repository.save(new SystemSetting(key, value));
        return ResponseEntity.ok("Saved: " + key);
    }
}
