package EmailNotification.Repository;

import EmailNotification.Entity.OtpEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpEntity, Long> {

    // Clean query for latest OTP by email
    @Query("SELECT o FROM OtpEntity o WHERE o.email = :email ORDER BY o.createdAt DESC LIMIT 1")
    Optional<OtpEntity> findLatestOtpByEmail(@Param("email") String email);
}
