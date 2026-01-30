package com.webknot.webtrak.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Register user credentials (internal use by user-service)")
public class RegisterCredentialsRequest {

    @NotBlank
    @Email
    @Schema(required = true)
    private String email;

    @Schema(description = "Employee ID")
    private String employeeId;

    @NotBlank
    @Size(min = 6)
    @Schema(required = true)
    private String password;

    @Schema(description = "Global roles")
    private Set<String> roles;
}
