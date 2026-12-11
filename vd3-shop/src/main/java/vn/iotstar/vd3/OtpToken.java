package vn.iotstar.vd3;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "otp_tokens", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "purpose"}))
class OtpToken {
    enum Purpose { REGISTER, RESET }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Purpose purpose;
    @Column(nullable = false, length = 100)
    private String codeHash;
    private Instant issuedAt;
    private Instant expiresAt;
    private int attempts;
    private boolean used;

    protected OtpToken() {}

    OtpToken(User user, Purpose purpose) {
        this.user = user;
        this.purpose = purpose;
    }

    boolean canResend(Instant now) {
        return issuedAt == null || !issuedAt.plusSeconds(60).isAfter(now);
    }

    void issue(String hash, Instant now) {
        codeHash = hash;
        issuedAt = now;
        expiresAt = now.plusSeconds(300);
        attempts = 5;
        used = false;
    }

    boolean consume(String code, Instant now, org.springframework.security.crypto.password.PasswordEncoder encoder) {
        if (used || attempts == 0 || !expiresAt.isAfter(now)) {
            return false;
        }
        attempts--;
        used = encoder.matches(code, codeHash);
        return used;
    }
}
