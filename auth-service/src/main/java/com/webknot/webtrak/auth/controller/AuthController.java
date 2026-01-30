package com.webknot.webtrak.auth.controller;

import com.webknot.webtrak.auth.dto.LoginRequest;
import com.webknot.webtrak.auth.dto.LoginResponse;
import com.webknot.webtrak.auth.dto.RegisterCredentialsRequest;
import com.webknot.webtrak.auth.service.AuthService;
import com.webknot.webtrak.auth.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication and JWT APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate with email and password, returns JWT")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register credentials", description = "Register user credentials (Admin only)")
    public ResponseEntity<ApiResponse<Map<String, String>>> register(
            @Valid @RequestBody RegisterCredentialsRequest request) {
        UUID userId = authService.registerCredentials(request, "admin");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(Map.of("userId", userId.toString())));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate token", description = "Validate JWT token")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validate(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7) : null;
        if (token == null) {
            return ResponseEntity.ok(ApiResponse.success(Map.of("valid", false)));
        }
        try {
            authService.validateToken(token);
            return ResponseEntity.ok(ApiResponse.success(Map.of("valid", true)));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.success(Map.of("valid", false)));
        }
    }
}
