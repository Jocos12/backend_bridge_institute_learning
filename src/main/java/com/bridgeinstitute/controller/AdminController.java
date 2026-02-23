package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.admin.CreateUserRequest;
import com.bridgeinstitute.dto.admin.LoginHistoryResponse;
import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.dto.user.UserResponse;
import com.bridgeinstitute.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User created. Password reset email sent.", adminService.createUser(request)));
    }

    @GetMapping("/login-history")
    public ResponseEntity<ApiResponse<List<LoginHistoryResponse>>> getLastLogins(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(adminService.getLastLogins(limit)));
    }
}
