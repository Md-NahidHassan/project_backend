package EcoNexusBackend.model; // আপনার প্রজেক্টের প্যাকেজ নাম অনুযায়ী পরিবর্তন করা হয়েছে

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "broadcast_history")
@Data
public class BroadcastHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT") 
    private String message;

    private int totalRecipients;

    private int successfulDeliveries;

    private LocalDateTime broadcastTime;
}