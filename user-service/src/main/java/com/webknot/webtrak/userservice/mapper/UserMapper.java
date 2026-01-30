package com.webknot.webtrak.userservice.mapper;

import com.webknot.webtrak.userservice.dto.UserResponse;
import com.webknot.webtrak.userservice.dto.UserUpdateRequest;
import com.webknot.webtrak.userservice.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .employeeId(user.getEmployeeId())
                .fullName(user.getFullName())
                .userType(user.getUserType())
                .status(user.getStatus())
                .profilePictureUrl(user.getProfilePictureUrl())
                .roles(user.getRoles())
                .createdAt(user.getCreatedAt())
                .createdBy(user.getCreatedBy())
                .updatedAt(user.getUpdatedAt())
                .updatedBy(user.getUpdatedBy())
                .build();
    }

    public void updateEntity(User user, UserUpdateRequest request) {
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getUserType() != null) user.setUserType(request.getUserType());
        if (request.getStatus() != null) user.setStatus(request.getStatus());
        if (request.getProfilePictureUrl() != null) user.setProfilePictureUrl(request.getProfilePictureUrl());
        if (request.getRoles() != null) user.setRoles(request.getRoles());
    }
}
