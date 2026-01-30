package com.webknot.webtrak.userservice.dto;

import com.webknot.webtrak.userservice.entity.GlobalRole;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User response")
public class UserResponse {

    private UUID id;
    private String email;
    private String employeeId;
    private String fullName;
    private UserType userType;
    private UserStatus status;
    private String profilePictureUrl;
    private Set<GlobalRole> roles;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
