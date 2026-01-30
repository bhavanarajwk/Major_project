package com.webknot.webtrak.userservice.service;

import com.webknot.webtrak.userservice.dto.UserCreateRequest;
import com.webknot.webtrak.userservice.dto.UserResponse;
import com.webknot.webtrak.userservice.dto.UserUpdateRequest;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {

    UserResponse createUser(UserCreateRequest request, String adminPassword, String createdBy);

    UserResponse getByEmail(String email);

    UserResponse getByEmployeeId(String employeeId);

    UserResponse getById(UUID id);

    UserResponse updateProfile(UUID userId, UserUpdateRequest request, String updatedBy);

    UserResponse updateUserByHr(UUID userId, UserUpdateRequest request, String updatedBy);

    Page<UserResponse> listUsersHr(String search, UserType userType, UserStatus status, Pageable pageable);
}
