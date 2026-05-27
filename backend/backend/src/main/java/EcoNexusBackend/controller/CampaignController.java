package EcoNexusBackend.controller;

import EcoNexusBackend.model.Campaign;
import EcoNexusBackend.service.CampaignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@CrossOrigin(origins = "http://localhost:3000")
public class CampaignController {

    @Autowired
    private CampaignService campaignService;

    @GetMapping
    public ResponseEntity<List<Campaign>> getAll() {
        return ResponseEntity.ok(campaignService.getAllCampaigns());
    }

    @PostMapping
    public ResponseEntity<Campaign> createCampaign(
            @ModelAttribute Campaign campaign,
            @RequestParam(value = "image", required = false) MultipartFile file,
            @RequestParam(value = "qrFiles", required = false) List<MultipartFile> qrFiles,
            @RequestParam(value = "qrProviders", required = false) List<String> qrProviders,
            @RequestParam(value = "qrNumbers", required = false) List<String> qrNumbers,
            @RequestParam(value = "qrExistingPaths", required = false) List<String> qrExistingPaths
    ) {
        try {
            Campaign saved = campaignService.saveCampaign(campaign, file, qrFiles, qrProviders, qrNumbers, qrExistingPaths);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Campaign> updateCampaign(
            @PathVariable Long id,
            @ModelAttribute Campaign campaignDetails,
            @RequestParam(value = "image", required = false) MultipartFile file,
            @RequestParam(value = "qrFiles", required = false) List<MultipartFile> qrFiles,
            @RequestParam(value = "qrProviders", required = false) List<String> qrProviders,
            @RequestParam(value = "qrNumbers", required = false) List<String> qrNumbers,
            @RequestParam(value = "qrExistingPaths", required = false) List<String> qrExistingPaths
    ) {
        try {
            Campaign updated = campaignService.updateCampaign(id, campaignDetails, file, qrFiles, qrProviders, qrNumbers, qrExistingPaths);
            return ResponseEntity.ok(updated);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ResponseEntity.noContent().build();
    }
}