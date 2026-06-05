package EcoNexusBackend.service;

import EcoNexusBackend.repository.*;
import EcoNexusBackend.model.*;
import EcoNexusBackend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private AcademicResourceRepository academicResourceRepository;

    @Autowired
    private PublicResourceRepository publicResourceRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private BloodDonationRepository bloodDonationRepository;

    @Autowired
    private NeedResourceRepository needResourceRepository;

    @Autowired
    private NotificationService notificationService;

    public Comment addComment(Comment comment) {
        Comment savedComment = commentRepository.save(comment);

        String ownerEmail = null;
        if (comment.getResourceType() != null && comment.getResourceId() != null) {
            String type = comment.getResourceType().toUpperCase();
            Long id = comment.getResourceId();
            if ("ACADEMIC".equals(type)) {
                AcademicResource resource = academicResourceRepository.findById(id).orElse(null);
                if (resource != null) ownerEmail = resource.getPostedByEmail();
            } else if ("PUBLIC".equals(type)) {
                PublicResource resource = publicResourceRepository.findById(id).orElse(null);
                if (resource != null) ownerEmail = resource.getUserEmail();
            } else if ("CAMPAIGN".equals(type)) {
                Campaign campaign = campaignRepository.findById(id).orElse(null);
                if (campaign != null) ownerEmail = campaign.getUserEmail(); // Need to check if Campaign has userEmail, usually they do
            } else if ("BLOOD_DONATION".equals(type)) {
                BloodDonationRequest req = bloodDonationRepository.findById(id).orElse(null);
                if (req != null) ownerEmail = req.getPostedByEmail();
            } else if ("NEED_RESOURCE".equals(type)) {
                NeedResourceRequest req = needResourceRepository.findById(id).orElse(null);
                if (req != null) ownerEmail = req.getPostedByEmail();
            }
        }

        if (ownerEmail != null && !ownerEmail.isEmpty()) {
            notificationService.createAndSendNotification(
                    ownerEmail,
                    comment.getUserEmail(),
                    comment.getResourceType(),
                    comment.getResourceId(),
                    comment.getUserName() + " commented on your post"
            );
        }

        return savedComment;
    }

    public List<Comment> getComments(String type, Long id) {
        return commentRepository.findByResourceTypeAndResourceIdOrderByCreatedAtDesc(type, id);
    }

    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}
