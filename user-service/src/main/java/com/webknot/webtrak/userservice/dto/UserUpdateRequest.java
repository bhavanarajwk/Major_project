package com.webknot.webtrak.userservice.dto;

import com.webknot.webtrak.userservice.entity.GlobalRole;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update user/profile request")
public class UserUpdateRequest {

    @Schema(description = "Full name")
    private String fullName;

    @Schema(description = "User type")
    private UserType userType;

    @Schema(description = "Status")
    private UserStatus status;

    @Schema(description = "Profile picture URL")
    private String profilePictureUrl;

    @Schema(description = "Global roles (HR/Admin only)")
    private Set<GlobalRole> roles;
}
