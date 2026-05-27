package EcoNexusBackend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "online_donations")
public class Transaction {
    @Id
    private String tranId; // Unique transaction ID
    private Double amount; // Amount entered by donor
    private Long campaignId;
    private String status; // PENDING, SUCCESS, FAILED
    private LocalDateTime createdAt = LocalDateTime.now();
}