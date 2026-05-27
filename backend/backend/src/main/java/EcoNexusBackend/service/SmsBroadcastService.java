package EcoNexusBackend.service;

import EcoNexusBackend.model.BroadcastHistory;
import EcoNexusBackend.repository.BroadcastHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SmsBroadcastService {

    @Autowired
    private BroadcastHistoryRepository broadcastHistoryRepository;

    @Autowired
    private EcoNexusBackend.repository.SystemSettingRepository systemSettingRepository;

    @Value("${sms.gateway.endpoint:http://192.168.0.216:8082}")
    private String smsGatewayEndpoint;

    @Value("${sms.gateway.token:b2c07958-bf84-46ff-b104-45c4f820d931}")
    private String smsGatewayToken;

    @Value("${sms.gateway.delay:5000}")
    private long smsGatewayDelay;

    private String getDynamicSmsEndpoint() {
        return systemSettingRepository.findById("sms_gateway_endpoint")
                .map(EcoNexusBackend.model.SystemSetting::getValue)
                .filter(val -> !val.isBlank())
                .orElse(smsGatewayEndpoint);
    }

    private String getDynamicSmsToken() {
        return systemSettingRepository.findById("sms_gateway_token")
                .map(EcoNexusBackend.model.SystemSetting::getValue)
                .filter(val -> !val.isBlank())
                .orElse(smsGatewayToken);
    }

    @Async
    public void broadcastSmsFromCsv(MultipartFile file, String message) {
        List<String> phoneNumbers = parseCsvForPhones(file);
        int successfulCount = 0;

        RestTemplate restTemplate = new RestTemplate();
        String currentEndpoint = getDynamicSmsEndpoint();
        String currentToken = getDynamicSmsToken();

        System.out.println("🔧 SMS Config — Endpoint: " + currentEndpoint
                + " | Token: " + (currentToken.length() > 8 ? currentToken.substring(0, 8) + "..." : currentToken));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", currentToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        for (String phone : phoneNumbers) {
            try {
                // Ensure phone number only contains digits and optional '+'
                String cleanPhone = phone.replaceAll("[^\\d+]", "");
                if (cleanPhone.isEmpty()) {
                    System.err.println("⚠️ Skipping invalid phone number: " + phone);
                    continue;
                }

                java.util.Map<String, String> body = new java.util.HashMap<>();
                body.put("to", cleanPhone);
                body.put("message", message);

                HttpEntity<java.util.Map<String, String>> entity = new HttpEntity<>(body, headers);
                
                System.out.println("📡 Sending SMS to " + cleanPhone + " via " + currentEndpoint);
                
                ResponseEntity<String> response = restTemplate.postForEntity(currentEndpoint, entity, String.class);
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    successfulCount++;
                    System.out.println("✅ SMS sent to " + cleanPhone);
                } else {
                    System.err.println("❌ Failed to send SMS to " + cleanPhone + ". Status: " + response.getStatusCode());
                }

                // Anti-spam delay (configurable in application.properties)
                Thread.sleep(smsGatewayDelay);

            } catch (Exception e) {
                System.err.println("❌ Failed to send SMS to " + phone + ": " + e.getMessage());
            }
        }

        // Save to History
        BroadcastHistory history = new BroadcastHistory();
        history.setMessage("[SMS] " + message);
        history.setTotalRecipients(phoneNumbers.size());
        history.setSuccessfulDeliveries(successfulCount);
        history.setBroadcastTime(LocalDateTime.now());
        broadcastHistoryRepository.save(history);

        System.out.println("📊 Broadcast complete. Sent " + successfulCount + "/" + phoneNumbers.size() + " SMS.");
    }

    private String encodeParam(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }

    private List<String> parseCsvForPhones(MultipartFile file) {
        List<String> phones = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            String[] headers = null;
            int phoneIdx = -1;

            if ((line = reader.readLine()) != null) {
                headers = line.split(",");
                for (int i = 0; i < headers.length; i++) {
                    String h = headers[i].trim().toLowerCase().replaceAll("\"", "");
                    if (h.contains("phone") || h.contains("mobile") || h.contains("number")) {
                        phoneIdx = i;
                        break;
                    }
                }
            }

            // Fallback: use first column if no phone header found
            if (phoneIdx == -1) phoneIdx = 0;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] cols = line.split(",");
                if (cols.length > phoneIdx) {
                    String phone = cols[phoneIdx].trim().replaceAll("\"", "");
                    if (!phone.isEmpty()) {
                        phones.add(phone);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("CSV Parsing error: " + e.getMessage());
        }
        System.out.println("📋 Parsed " + phones.size() + " phone numbers from CSV.");
        return phones;
    }

    public List<BroadcastHistory> getAllHistory() {
        return broadcastHistoryRepository.findAll();
    }
}
