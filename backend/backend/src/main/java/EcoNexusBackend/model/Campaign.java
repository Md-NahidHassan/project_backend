package EcoNexusBackend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;
    private Double goal;
    private Double collected = 0.0;

    private Integer duration;
    private Integer daysLeft;
    private Integer donors = 0;

    // Cover image of the campaign
    private String imagePath;

    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime createdAt;

    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endTime;

    @Column(name = "ssl_commerz_enabled")
    private Boolean sslCommerzEnabled = true;

    private int viewCount = 0;
    private int likeCount = 0;
    private int loveCount = 0;
    private int sadCount = 0;

    // -- DYNAMIC LIST FOR ALL PAYMENT METHODS (bKash, Nagad, Bank, etc.) --
    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaymentQR> paymentQRs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.duration == null) {
            this.duration = 30;
        }
        this.daysLeft = this.duration;
        this.endTime = this.createdAt.plusDays(this.duration);
    }

    private String firebaseUid;
    private String userEmail;

    // Helper method to sync bidirectional relationship
    public void addPaymentQR(PaymentQR qr) {
        paymentQRs.add(qr);
        qr.setCampaign(this);
    }

    // --- GETTERS AND SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirebaseUid() { return firebaseUid; }
    public void setFirebaseUid(String firebaseUid) { this.firebaseUid = firebaseUid; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Double getGoal() { return goal; }
    public void setGoal(Double goal) { this.goal = goal; }

    public Double getCollected() { return collected; }
    public void setCollected(Double collected) { this.collected = collected; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Integer getDaysLeft() { return daysLeft; }
    public void setDaysLeft(Integer daysLeft) { this.daysLeft = daysLeft; }

    public Integer getDonors() { return donors; }
    public void setDonors(Integer donors) { this.donors = donors; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public List<PaymentQR> getPaymentQRs() { return paymentQRs; }
    public void setPaymentQRs(List<PaymentQR> paymentQRs) { this.paymentQRs = paymentQRs; }

    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getLoveCount() { return loveCount; }
    public void setLoveCount(int loveCount) { this.loveCount = loveCount; }

    public int getSadCount() { return sadCount; }
    public void setSadCount(int sadCount) { this.sadCount = sadCount; }

    public boolean isSslCommerzEnabled() { return sslCommerzEnabled != null ? sslCommerzEnabled : true; }
    public void setSslCommerzEnabled(Boolean sslCommerzEnabled) { this.sslCommerzEnabled = sslCommerzEnabled != null ? sslCommerzEnabled : true; }
}