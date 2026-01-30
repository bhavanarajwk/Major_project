package com.webknot.webtrak.userservice.dto;

import com.webknot.webtrak.userservice.entity.GlobalRole;
import com.webknot.webtrak.userservice.entity.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Create user request (Admin only)")
public class UserCreateRequest {

    @NotBlank(message = "Email is required")
    @Email
    @Schema(required = true)
    private String email;

    @Schema(description = "Employee ID")
    private String employeeId;

    @Schema(description = "Full name")
    private String fullName;

    @NotNull
    @Schema(required = true)
    private UserType userType;

    @Schema(description = "Initial password (required for creation)")
    @Size(min = 6)
    private String password;

    @Schema(description = "Global roles (default: EMPLOYEE)")
    private Set<GlobalRole> roles;
}
