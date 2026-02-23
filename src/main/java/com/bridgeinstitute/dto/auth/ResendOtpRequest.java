package com.bridgeinstitute.dto.auth;

import com.bridgeinstitute.entity.OtpVerification;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResendOtpRequest {

    @NotBlank
    @Email
    private String email;

    private OtpVerification.OtpType type = OtpVerification.OtpType.REGISTRATION;
}
