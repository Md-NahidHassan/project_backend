package EcoNexusBackend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "resource_reactions")
@Data
public class Reaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long resourceId;
    private String resourceType; // ACADEMIC or PUBLIC
    private String userEmail;
    private String reactionType; // LIKE, LOVE, SAD
}
