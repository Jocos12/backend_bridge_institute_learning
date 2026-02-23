package com.bridgeinstitute.dto.user;

import com.bridgeinstitute.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private Boolean verified;
    private String preferredLanguage;
    private String profileImageUrl;
    private Boolean requiresPasswordReset;
    private LocalDateTime createdAt;
}
