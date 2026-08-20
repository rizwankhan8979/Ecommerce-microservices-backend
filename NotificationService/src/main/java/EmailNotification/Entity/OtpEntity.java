package EmailNotification.Entity;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp_details")
@NoArgsConstructor
public class OtpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private int otp;
    private LocalDateTime createdAt;
    private LocalDateTime expiryTime;// e.g. 5 minute expiry
    private boolean isVerified;  // true/false

    public OtpEntity(Long id, String email,
                     int otp, LocalDateTime createdAt,
                     LocalDateTime expiryTime, boolean isVerified) {
        this.id = id;
        this.email = email;
        this.otp = otp;
        this.createdAt = createdAt;
        this.expiryTime = expiryTime;
        this.isVerified = isVerified;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getOtp() {
        return otp;
    }

    public void setOtp(int otp) {
        this.otp = otp;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }
}
