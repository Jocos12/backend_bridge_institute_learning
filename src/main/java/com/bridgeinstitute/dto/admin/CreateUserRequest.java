package com.bridgeinstitute.dto.admin;

import com.bridgeinstitute.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Email
    private String email;

    private String password; // Optional - if null, temp password + reset on first login

    @NotNull
    private Role role;
}
