package EcoNexusBackend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "blood_donation_requests")
@JsonIgnoreProperties(ignoreUnknown = true)
public class BloodDonationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bloodGroup;      // A+, A-, B+, B-, AB+, AB-, O+, O-
    private String patientName;
    private String hospitalName;
    private String location;
    private String requiredTime;    // e.g. "2026-05-28T10:00"
    private Integer requiredBags;
    private String contactNumber;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private String postedBy;
    private String postedByEmail;
    private String firebaseUid;

    private boolean urgent = false;

    // No admin approval — always ACTIVE
    private String status = "ACTIVE";

    private LocalDateTime createdAt = LocalDateTime.now();

    private int viewCount   = 0;
    private int likeCount   = 0;
    private int loveCount   = 0;
    private int sadCount    = 0;

    // ── getters / setters ──────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getRequiredTime() { return requiredTime; }
    public void setRequiredTime(String requiredTime) { this.requiredTime = requiredTime; }

    public Integer getRequiredBags() { return requiredBags; }
    public void setRequiredBags(Integer requiredBags) { this.requiredBags = requiredBags; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public String getPostedByEmail() { return postedByEmail; }
    public void setPostedByEmail(String postedByEmail) { this.postedByEmail = postedByEmail; }

    public String getFirebaseUid() { return firebaseUid; }
    public void setFirebaseUid(String firebaseUid) { this.firebaseUid = firebaseUid; }

    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getLoveCount() { return loveCount; }
    public void setLoveCount(int loveCount) { this.loveCount = loveCount; }

    public int getSadCount() { return sadCount; }
    public void setSadCount(int sadCount) { this.sadCount = sadCount; }
}
