package EcoNexusBackend.controller;

import EcoNexusBackend.repository.BroadcastHistoryRepository;
import EcoNexusBackend.service.BroadcastService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/broadcast")
@CrossOrigin(origins = "http://localhost:3000")
public class BroadcastController {

    @Autowired
    private BroadcastService broadcastService;

    @Autowired
    private EcoNexusBackend.service.SmsBroadcastService smsBroadcastService;

    @Autowired
    private BroadcastHistoryRepository broadcastHistoryRepository;

    @Autowired
    private EcoNexusBackend.repository.SystemSettingRepository systemSettingRepository;

    @Value("${sms.gateway.endpoint:http://192.168.0.216:8082}")
    private String smsGatewayEndpoint;

    @Value("${sms.gateway.token:b2c07958-bf84-46ff-b104-45c4f820d931}")
    private String smsGatewayToken;

    @GetMapping("/config")
    public ResponseEntity<?> getSmsConfig() {
        String endpoint = systemSettingRepository.findById("sms_gateway_endpoint")
                .map(EcoNexusBackend.model.SystemSetting::getValue)
                .filter(val -> !val.isBlank())
                .orElse(smsGatewayEndpoint);
        String token = systemSettingRepository.findById("sms_gateway_token")
                .map(EcoNexusBackend.model.SystemSetting::getValue)
                .filter(val -> !val.isBlank())
                .orElse(smsGatewayToken);

        java.util.Map<String, String> config = new java.util.HashMap<>();
        config.put("endpoint", endpoint);
        config.put("token", token);
        return ResponseEntity.ok(config);
    }

    @PostMapping("/config")
    public ResponseEntity<String> updateSmsConfig(
            @RequestParam("endpoint") String endpoint,
            @RequestParam("token") String token) {
        systemSettingRepository.save(new EcoNexusBackend.model.SystemSetting("sms_gateway_endpoint", endpoint));
        systemSettingRepository.save(new EcoNexusBackend.model.SystemSetting("sms_gateway_token", token));
        return ResponseEntity.ok("Configuration updated");
    }

    @PostMapping("/email")
    public ResponseEntity<String> broadcastEmail(
            @RequestParam("file") MultipartFile file,
            @RequestParam("message") String message) {
        try {
            broadcastService.processAndSendBroadcast(file, message);
            return ResponseEntity.ok("Email broadcast initiated!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/sms")
    public ResponseEntity<String> broadcastSms(
            @RequestParam("file") MultipartFile file,
            @RequestParam("message") String message) {
        try {
            smsBroadcastService.broadcastSmsFromCsv(file, message);
            return ResponseEntity.ok("SMS broadcast initiated!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getBroadcastHistory() {
        return ResponseEntity.ok(smsBroadcastService.getAllHistory());
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<String> deleteBroadcastHistory(@PathVariable Long id) {
        if (!broadcastHistoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        broadcastHistoryRepository.deleteById(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}