package com.bridgeinstitute.repository;

import com.bridgeinstitute.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findByEmailAndOtpAndTypeAndUsedFalseAndExpiresAtAfter(
            String email, String otp, OtpVerification.OtpType type, LocalDateTime now);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE OtpVerification o SET o.used = true WHERE o.email = :email AND o.type = :type")
    void invalidateAllByEmailAndType(@Param("email") String email, @Param("type") OtpVerification.OtpType type);

    @Query("SELECT o FROM OtpVerification o WHERE o.email = :email AND o.type = :type AND o.used = false AND o.expiresAt > :now ORDER BY o.createdAt DESC")
    Optional<OtpVerification> findLatestValidByEmailAndType(
            @Param("email") String email, @Param("type") OtpVerification.OtpType type, @Param("now") LocalDateTime now);
}
