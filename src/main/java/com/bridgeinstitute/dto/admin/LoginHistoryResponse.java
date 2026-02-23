package com.bridgeinstitute.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginHistoryResponse {

    private Long id;
    private Long userId;
    private String userName;
    private String email;
    private String profileImageUrl;
    private String ipAddress;
    private LocalDateTime loginAt;
}
