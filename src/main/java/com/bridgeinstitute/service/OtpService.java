package com.bridgeinstitute.service;

import com.bridgeinstitute.entity.OtpVerification;
import com.bridgeinstitute.repository.OtpVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${otp.expiration-minutes:10}")
    private int expirationMinutes;

    @Value("${otp.length:6}")
    private int otpLength;

    @Transactional
    public String generateAndSaveOtp(String email, OtpVerification.OtpType type) {
        otpRepository.invalidateAllByEmailAndType(email, type);

        String otp = generateOtp();
        OtpVerification otpVerification = OtpVerification.builder()
                .email(email)
                .otp(otp)
                .expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
                .type(type)
                .build();
        otpRepository.save(otpVerification);
        return otp;
    }

    @Transactional
    public boolean verifyOtp(String email, String otp, OtpVerification.OtpType type) {
        return otpRepository.findByEmailAndOtpAndTypeAndUsedFalseAndExpiresAtAfter(
                email, otp, type, LocalDateTime.now()
        ).map(otpRecord -> {
            otpRecord.setUsed(true);
            otpRepository.save(otpRecord);
            return true;
        }).orElse(false);
    }

    private String generateOtp() {
        return IntStream.range(0, otpLength)
                .mapToObj(i -> String.valueOf(RANDOM.nextInt(10)))
                .collect(Collectors.joining());
    }
}
