package com.webknot.webtrak.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Login response with JWT")
public class LoginResponse {

    @Schema(description = "JWT access token")
    private String accessToken;

    @Schema(description = "Token type")
    private String tokenType;

    @Schema(description = "Expiration in seconds")
    private Long expiresIn;

    @Schema(description = "User email")
    private String email;

    @Schema(description = "User roles")
    private Set<String> roles;

    @Schema(description = "User ID")
    private String userId;
}
