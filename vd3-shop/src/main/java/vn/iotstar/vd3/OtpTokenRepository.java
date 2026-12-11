package vn.iotstar.vd3;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findByUserAndPurpose(User user, OtpToken.Purpose purpose);
    void deleteByUser(User user);
}
