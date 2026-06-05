package EcoNexusBackend.controller;

import EcoNexusBackend.model.AcademicResource;
import EcoNexusBackend.model.PublicResource;
import EcoNexusBackend.model.Campaign;
import EcoNexusBackend.model.Reaction;
import EcoNexusBackend.model.BloodDonationRequest;
import EcoNexusBackend.model.NeedResourceRequest;
import EcoNexusBackend.repository.AcademicResourceRepository;
import EcoNexusBackend.repository.PublicResourceRepository;
import EcoNexusBackend.repository.CampaignRepository;
import EcoNexusBackend.repository.ReactionRepository;
import EcoNexusBackend.repository.BloodDonationRepository;
import EcoNexusBackend.repository.NeedResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins = "*")
public class ResourceController {

    @Autowired
    private AcademicResourceRepository academicResourceRepository;

    @Autowired
    private PublicResourceRepository publicResourceRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private ReactionRepository reactionRepository;

    @Autowired
    private BloodDonationRepository bloodDonationRepository;

    @Autowired
    private NeedResourceRepository needResourceRepository;

    @PutMapping("/view/{type}/{id}")
    public ResponseEntity<?> incrementView(@PathVariable String type, @PathVariable Long id) {
        if ("ACADEMIC".equalsIgnoreCase(type)) {
            AcademicResource resource = academicResourceRepository.findById(id).orElse(null);
            if (resource != null) {
                resource.setViewCount(resource.getViewCount() + 1);
                academicResourceRepository.save(resource);
                return ResponseEntity.ok(resource);
            }
        } else if ("PUBLIC".equalsIgnoreCase(type)) {
            PublicResource resource = publicResourceRepository.findById(id).orElse(null);
            if (resource != null) {
                resource.setViewCount(resource.getViewCount() + 1);
                publicResourceRepository.save(resource);
                return ResponseEntity.ok(resource);
            }
        } else if ("CAMPAIGN".equalsIgnoreCase(type)) {
            Campaign campaign = campaignRepository.findById(id).orElse(null);
            if (campaign != null) {
                campaign.setViewCount(campaign.getViewCount() + 1);
                campaignRepository.save(campaign);
                return ResponseEntity.ok(campaign);
            }
        } else if ("BLOOD_DONATION".equalsIgnoreCase(type)) {
            BloodDonationRequest req = bloodDonationRepository.findById(id).orElse(null);
            if (req != null) {
                req.setViewCount(req.getViewCount() + 1);
                bloodDonationRepository.save(req);
                return ResponseEntity.ok(req);
            }
        } else if ("NEED_RESOURCE".equalsIgnoreCase(type)) {
            NeedResourceRequest req = needResourceRepository.findById(id).orElse(null);
            if (req != null) {
                req.setViewCount(req.getViewCount() + 1);
                needResourceRepository.save(req);
                return ResponseEntity.ok(req);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @Autowired
    private EcoNexusBackend.service.NotificationService notificationService;

    @PutMapping("/react/{type}/{id}/{reactionType}/{userEmail}")
    public ResponseEntity<?> handleReact(@PathVariable String type, @PathVariable Long id, 
                                         @PathVariable String reactionType, @PathVariable String userEmail) {
        
        Optional<Reaction> existingReaction = reactionRepository.findByResourceIdAndResourceTypeAndUserEmail(id, type.toUpperCase(), userEmail);
        String ownerEmail = null;
        Object updatedResource = null;

        if ("ACADEMIC".equalsIgnoreCase(type)) {
            AcademicResource resource = academicResourceRepository.findById(id).orElse(null);
            if (resource == null) return ResponseEntity.notFound().build();
            ownerEmail = resource.getPostedByEmail();
            
            if (existingReaction.isPresent()) {
                Reaction r = existingReaction.get();
                if (r.getReactionType().equalsIgnoreCase(reactionType)) {
                    decrementCount(resource, r.getReactionType());
                    reactionRepository.delete(r);
                } else {
                    decrementCount(resource, r.getReactionType());
                    incrementCount(resource, reactionType);
                    r.setReactionType(reactionType.toUpperCase());
                    reactionRepository.save(r);
                }
            } else {
                incrementCount(resource, reactionType);
                Reaction newR = new Reaction();
                newR.setResourceId(id);
                newR.setResourceType(type.toUpperCase());
                newR.setUserEmail(userEmail);
                newR.setReactionType(reactionType.toUpperCase());
                reactionRepository.save(newR);
            }
            academicResourceRepository.save(resource);
            updatedResource = resource;
            
        } else if ("PUBLIC".equalsIgnoreCase(type)) {
            PublicResource resource = publicResourceRepository.findById(id).orElse(null);
            if (resource == null) return ResponseEntity.notFound().build();
            ownerEmail = resource.getUserEmail();
            
            if (existingReaction.isPresent()) {
                Reaction r = existingReaction.get();
                if (r.getReactionType().equalsIgnoreCase(reactionType)) {
                    decrementCount(resource, r.getReactionType());
                    reactionRepository.delete(r);
                } else {
                    decrementCount(resource, r.getReactionType());
                    incrementCount(resource, reactionType);
                    r.setReactionType(reactionType.toUpperCase());
                    reactionRepository.save(r);
                }
            } else {
                incrementCount(resource, reactionType);
                Reaction newR = new Reaction();
                newR.setResourceId(id);
                newR.setResourceType(type.toUpperCase());
                newR.setUserEmail(userEmail);
                newR.setReactionType(reactionType.toUpperCase());
                reactionRepository.save(newR);
            }
            publicResourceRepository.save(resource);
            updatedResource = resource;
        } else if ("CAMPAIGN".equalsIgnoreCase(type)) {
            Campaign campaign = campaignRepository.findById(id).orElse(null);
            if (campaign == null) return ResponseEntity.notFound().build();
            ownerEmail = campaign.getUserEmail();

            if (existingReaction.isPresent()) {
                Reaction r = existingReaction.get();
                if (r.getReactionType().equalsIgnoreCase(reactionType)) {
                    decrementCount(campaign, r.getReactionType());
                    reactionRepository.delete(r);
                } else {
                    decrementCount(campaign, r.getReactionType());
                    incrementCount(campaign, reactionType);
                    r.setReactionType(reactionType.toUpperCase());
                    reactionRepository.save(r);
                }
            } else {
                incrementCount(campaign, reactionType);
                Reaction newR = new Reaction();
                newR.setResourceId(id);
                newR.setResourceType(type.toUpperCase());
                newR.setUserEmail(userEmail);
                newR.setReactionType(reactionType.toUpperCase());
                reactionRepository.save(newR);
            }
            campaignRepository.save(campaign);
            updatedResource = campaign;
        } else if ("BLOOD_DONATION".equalsIgnoreCase(type)) {
            BloodDonationRequest req = bloodDonationRepository.findById(id).orElse(null);
            if (req == null) return ResponseEntity.notFound().build();
            ownerEmail = req.getPostedByEmail();

            if (existingReaction.isPresent()) {
                Reaction r = existingReaction.get();
                if (r.getReactionType().equalsIgnoreCase(reactionType)) {
                    decrementCount(req, r.getReactionType());
                    reactionRepository.delete(r);
                } else {
                    decrementCount(req, r.getReactionType());
                    incrementCount(req, reactionType);
                    r.setReactionType(reactionType.toUpperCase());
                    reactionRepository.save(r);
                }
            } else {
                incrementCount(req, reactionType);
                Reaction newR = new Reaction();
                newR.setResourceId(id);
                newR.setResourceType(type.toUpperCase());
                newR.setUserEmail(userEmail);
                newR.setReactionType(reactionType.toUpperCase());
                reactionRepository.save(newR);
            }
            bloodDonationRepository.save(req);
            updatedResource = req;
        } else if ("NEED_RESOURCE".equalsIgnoreCase(type)) {
            NeedResourceRequest req = needResourceRepository.findById(id).orElse(null);
            if (req == null) return ResponseEntity.notFound().build();
            ownerEmail = req.getPostedByEmail();

            if (existingReaction.isPresent()) {
                Reaction r = existingReaction.get();
                if (r.getReactionType().equalsIgnoreCase(reactionType)) {
                    decrementCount(req, r.getReactionType());
                    reactionRepository.delete(r);
                } else {
                    decrementCount(req, r.getReactionType());
                    incrementCount(req, reactionType);
                    r.setReactionType(reactionType.toUpperCase());
                    reactionRepository.save(r);
                }
            } else {
                incrementCount(req, reactionType);
                Reaction newR = new Reaction();
                newR.setResourceId(id);
                newR.setResourceType(type.toUpperCase());
                newR.setUserEmail(userEmail);
                newR.setReactionType(reactionType.toUpperCase());
                reactionRepository.save(newR);
            }
            needResourceRepository.save(req);
            updatedResource = req;
        }
        
        if (updatedResource != null) {
            // We only send a notification if they haven't reacted previously or if they change reaction, let's just trigger on any new reaction that increases count. Actually, if existingReaction is NOT present, it means a new reaction. So we can put the condition. But wait, what if they just change reaction? Changing a reaction isn't a huge deal but let's notify anyway. Let's just notify if it wasn't a remove. Or just notify on exist.isPresent() == false.
            if (!existingReaction.isPresent() && ownerEmail != null) {
                notificationService.createAndSendNotification(
                    ownerEmail,
                    userEmail,
                    type.toUpperCase(),
                    id,
                    "Someone reacted " + reactionType + " to your post"
                );
            }
            return ResponseEntity.ok(updatedResource);
        }

        return ResponseEntity.notFound().build();
    }

    private void incrementCount(Object resource, String type) {
        if (resource instanceof AcademicResource r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(r.getLikeCount() + 1);
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(r.getLoveCount() + 1);
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(r.getSadCount() + 1);
        } else if (resource instanceof PublicResource r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(r.getLikeCount() + 1);
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(r.getLoveCount() + 1);
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(r.getSadCount() + 1);
        } else if (resource instanceof Campaign r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(r.getLikeCount() + 1);
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(r.getLoveCount() + 1);
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(r.getSadCount() + 1);
        } else if (resource instanceof BloodDonationRequest r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(r.getLikeCount() + 1);
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(r.getLoveCount() + 1);
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(r.getSadCount() + 1);
        } else if (resource instanceof NeedResourceRequest r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(r.getLikeCount() + 1);
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(r.getLoveCount() + 1);
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(r.getSadCount() + 1);
        }
    }

    private void decrementCount(Object resource, String type) {
        if (resource instanceof AcademicResource r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(Math.max(0, r.getLikeCount() - 1));
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(Math.max(0, r.getLoveCount() - 1));
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(Math.max(0, r.getSadCount() - 1));
        } else if (resource instanceof PublicResource r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(Math.max(0, r.getLikeCount() - 1));
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(Math.max(0, r.getLoveCount() - 1));
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(Math.max(0, r.getSadCount() - 1));
        } else if (resource instanceof Campaign r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(Math.max(0, r.getLikeCount() - 1));
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(Math.max(0, r.getLoveCount() - 1));
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(Math.max(0, r.getSadCount() - 1));
        } else if (resource instanceof BloodDonationRequest r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(Math.max(0, r.getLikeCount() - 1));
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(Math.max(0, r.getLoveCount() - 1));
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(Math.max(0, r.getSadCount() - 1));
        } else if (resource instanceof NeedResourceRequest r) {
            if ("LIKE".equalsIgnoreCase(type)) r.setLikeCount(Math.max(0, r.getLikeCount() - 1));
            else if ("LOVE".equalsIgnoreCase(type)) r.setLoveCount(Math.max(0, r.getLoveCount() - 1));
            else if ("SAD".equalsIgnoreCase(type)) r.setSadCount(Math.max(0, r.getSadCount() - 1));
        }
    }
    
    @GetMapping("/react/status/{type}/{id}/{userEmail}")
    public ResponseEntity<?> getReactStatus(@PathVariable String type, @PathVariable Long id, @PathVariable String userEmail) {
        Optional<Reaction> r = reactionRepository.findByResourceIdAndResourceTypeAndUserEmail(id, type.toUpperCase(), userEmail);
        return ResponseEntity.ok(r.orElse(null));
    }
}
