package EcoNexusBackend.service;

import EcoNexusBackend.model.Notification;
import EcoNexusBackend.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void createAndSendNotification(String recipientId, String senderId, String postType, Long postId, String message) {
        // Skip self-notifications
        if (recipientId != null && recipientId.equals(senderId)) {
            return;
        }
        
        Notification notif = new Notification();
        notif.setRecipientId(recipientId);
        notif.setSenderId(senderId);
        notif.setPostType(postType);
        notif.setPostId(postId);
        notif.setMessage(message);
        
        Notification saved = notificationRepository.save(notif);
        
        // Broadcast over WebSocket to specific user topic
        messagingTemplate.convertAndSend("/topic/notifications/" + recipientId, saved);
    }
}
