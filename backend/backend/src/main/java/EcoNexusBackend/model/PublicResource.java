package EcoNexusBackend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "public_resources")
@Data
public class PublicResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String category;
    private String conditionInfo; // e.g., New, Good, Used
    @Column(columnDefinition = "LONGTEXT")
    private String image;

    @Column(columnDefinition = "TEXT")
    private String description;

     // Base64 or Image URL
     @Column(columnDefinition = "LONGTEXT")
     private String fileUrl;// URL for downloading files (PDF/Docs)

    private String postedBy;
    private String userEmail;
    private String firebaseUid; // Necessary for real-time chat integration
    private String status = "Pending"; // Approved, Rejected, Pending
    private int viewCount = 0;
    private int likeCount = 0;
    private int loveCount = 0;
    private int sadCount = 0;

    private LocalDateTime createdAt = LocalDateTime.now();
}