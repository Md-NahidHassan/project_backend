package EcoNexusBackend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "need_resource_requests")
@Data
public class NeedResourceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String requestTitle;
    
    @Column(columnDefinition = "TEXT")
    private String description;

    private String category; // Academic or Public
    private String urgencyLevel; // Normal, High, Urgent
    
    // User details
    private String postedBy;
    private String postedByEmail;

    // Engagement stats
    private int viewCount = 0;
    private int likeCount = 0;
    private int loveCount = 0;
    private int sadCount = 0;

    private String status = "ACTIVE"; // Published immediately without admin approval

    private LocalDateTime createdAt = LocalDateTime.now();
}
