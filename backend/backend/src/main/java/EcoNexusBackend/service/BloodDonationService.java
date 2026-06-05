package EcoNexusBackend.service;

import EcoNexusBackend.model.BloodDonationRequest;
import EcoNexusBackend.repository.BloodDonationRepository;
import EcoNexusBackend.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BloodDonationService {

    @Autowired
    private BloodDonationRepository repository;

    @Autowired
    private UserAccountRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    public BloodDonationRequest create(BloodDonationRequest req) {
        req.setStatus("ACTIVE"); // Always active, no admin approval needed
        BloodDonationRequest saved = repository.save(req);
        
        // Notify all users about the emergency request
        userRepository.findAll().forEach(user -> {
            notificationService.createAndSendNotification(
                user.getEmail(),
                req.getPostedByEmail(),
                "BLOOD_DONATION",
                saved.getId(),
                "Emergency Blood Request!"
            );
        });
        
        return saved;
    }

    public List<BloodDonationRequest> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public BloodDonationRequest getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public BloodDonationRequest update(Long id, BloodDonationRequest updated) {
        BloodDonationRequest existing = repository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setBloodGroup(updated.getBloodGroup());
        existing.setPatientName(updated.getPatientName());
        existing.setHospitalName(updated.getHospitalName());
        existing.setLocation(updated.getLocation());
        existing.setRequiredTime(updated.getRequiredTime());
        existing.setRequiredBags(updated.getRequiredBags());
        existing.setContactNumber(updated.getContactNumber());
        existing.setReason(updated.getReason());
        existing.setUrgent(updated.isUrgent());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public BloodDonationRequest incrementView(Long id) {
        BloodDonationRequest req = repository.findById(id).orElse(null);
        if (req != null) {
            req.setViewCount(req.getViewCount() + 1);
            return repository.save(req);
        }
        return null;
    }

    public BloodDonationRequest react(Long id, String type, int delta) {
        BloodDonationRequest req = repository.findById(id).orElse(null);
        if (req != null) {
            switch (type.toUpperCase()) {
                case "LIKE": req.setLikeCount(Math.max(0, req.getLikeCount() + delta)); break;
                case "LOVE": req.setLoveCount(Math.max(0, req.getLoveCount() + delta)); break;
                case "SAD":  req.setSadCount (Math.max(0, req.getSadCount()  + delta)); break;
            }
            return repository.save(req);
        }
        return null;
    }
}
