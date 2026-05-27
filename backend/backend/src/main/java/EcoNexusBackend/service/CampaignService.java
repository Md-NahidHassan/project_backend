package EcoNexusBackend.service;

import EcoNexusBackend.model.Campaign;
import EcoNexusBackend.model.PaymentQR;
import EcoNexusBackend.repository.CampaignRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class CampaignService {

    @Autowired
    private CampaignRepository campaignRepository;

    private final String UPLOAD_DIR = "uploads/campaigns/";
    private final String QR_UPLOAD_DIR = "uploads/qrcodes/";

    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }

    @Transactional
    public Campaign saveCampaign(Campaign campaign, MultipartFile file, List<MultipartFile> qrFiles, List<String> qrProviders, List<String> qrNumbers, List<String> qrExistingPaths) throws IOException {
        if (file != null && !file.isEmpty()) {
            saveFile(file, UPLOAD_DIR, campaign::setImagePath);
        }
        processPaymentQRs(campaign, qrFiles, qrProviders, qrNumbers, qrExistingPaths);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign updateCampaign(Long id, Campaign campaignDetails, MultipartFile file, List<MultipartFile> qrFiles, List<String> qrProviders, List<String> qrNumbers, List<String> qrExistingPaths) throws IOException {
        Campaign existingCampaign = campaignRepository.findById(id).orElseThrow(() -> new RuntimeException("Campaign not found"));

        existingCampaign.setTitle(campaignDetails.getTitle());
        existingCampaign.setDescription(campaignDetails.getDescription());
        existingCampaign.setCategory(campaignDetails.getCategory());
        existingCampaign.setGoal(campaignDetails.getGoal());
        existingCampaign.setDuration(campaignDetails.getDuration());
        existingCampaign.setSslCommerzEnabled(campaignDetails.isSslCommerzEnabled());
        
        // Recalculate endTime and daysLeft based on the new duration
        if (existingCampaign.getCreatedAt() == null) {
            existingCampaign.setCreatedAt(java.time.LocalDateTime.now());
        }
        if (campaignDetails.getDuration() != null) {
            existingCampaign.setEndTime(existingCampaign.getCreatedAt().plusDays(campaignDetails.getDuration()));
        }

        if (file != null && !file.isEmpty()) {
            saveFile(file, UPLOAD_DIR, existingCampaign::setImagePath);
        }

        existingCampaign.getPaymentQRs().clear();
        processPaymentQRs(existingCampaign, qrFiles, qrProviders, qrNumbers, qrExistingPaths);

        return campaignRepository.save(existingCampaign);
    }

    private void processPaymentQRs(Campaign campaign, List<MultipartFile> qrFiles, List<String> qrProviders, List<String> qrNumbers, List<String> qrExistingPaths) throws IOException {
        if (qrNumbers == null) return;

        File qrDir = new File(QR_UPLOAD_DIR);
        if (!qrDir.exists()) qrDir.mkdirs();

        for (int i = 0; i < qrNumbers.size(); i++) {
            PaymentQR paymentQR = new PaymentQR();
            paymentQR.setAccountDetails(qrNumbers.get(i));
            paymentQR.setProvider((qrProviders != null && i < qrProviders.size()) ? qrProviders.get(i) : "Payment Method");

            // 1. Priority: Check if a NEW QR file is uploaded for this index
            if (qrFiles != null && i < qrFiles.size()) {
                MultipartFile qrFile = qrFiles.get(i);
                if (qrFile != null && !qrFile.isEmpty()) {
                    String originalName = qrFile.getOriginalFilename();
                    // We only skip if the file is explicitly a null-placeholder
                    if (originalName != null && !originalName.equalsIgnoreCase("null") && !originalName.isEmpty()) {
                        String qrFilename = System.currentTimeMillis() + "_qr_" + originalName;
                        Files.write(Paths.get(QR_UPLOAD_DIR, qrFilename), qrFile.getBytes());
                        paymentQR.setQrImagePath("/uploads/qrcodes/" + qrFilename);
                    }
                    // 2. If no new file, check if we have an EXISTING path to keep
                    else if (qrExistingPaths != null && i < qrExistingPaths.size() && qrExistingPaths.get(i) != null && !qrExistingPaths.get(i).isEmpty()) {
                        paymentQR.setQrImagePath(qrExistingPaths.get(i));
                    }
                }
            }
            campaign.addPaymentQR(paymentQR);
        }
    }

    private void saveFile(MultipartFile file, String dir, java.util.function.Consumer<String> setter) throws IOException {
        File directory = new File(dir);
        if (!directory.exists()) directory.mkdirs();
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Files.write(Paths.get(dir, filename), file.getBytes());
        setter.accept("/uploads/campaigns/" + filename);
    }

    public void deleteCampaign(Long id) {
        campaignRepository.deleteById(id);
    }
}