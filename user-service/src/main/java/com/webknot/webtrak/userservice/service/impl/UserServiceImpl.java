package com.webknot.webtrak.userservice.service.impl;

import com.webknot.webtrak.userservice.dto.UserCreateRequest;
import com.webknot.webtrak.userservice.dto.UserResponse;
import com.webknot.webtrak.userservice.dto.UserUpdateRequest;
import com.webknot.webtrak.userservice.entity.GlobalRole;
import com.webknot.webtrak.userservice.entity.User;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import com.webknot.webtrak.userservice.exception.BadRequestException;
import com.webknot.webtrak.userservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.userservice.exception.UnauthorizedException;
import com.webknot.webtrak.userservice.mapper.UserMapper;
import com.webknot.webtrak.userservice.repository.UserRepository;
import com.webknot.webtrak.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Value("${app.admin-password:admin}")
    private String adminPassword;

    @Override
    public UserResponse createUser(UserCreateRequest request, String adminPasswordHeader, String createdBy) {
        if (adminPasswordHeader == null || !adminPasswordHeader.equals(adminPassword)) {
            throw new UnauthorizedException("Admin password required for user creation");
        }
        if (userRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw new BadRequestException("User with email already exists: " + request.getEmail());
        }
        if (request.getEmployeeId() != null && !request.getEmployeeId().isBlank()
                && userRepository.existsByEmployeeIdAndDeletedFalse(request.getEmployeeId())) {
            throw new BadRequestException("User with employee ID already exists: " + request.getEmployeeId());
        }

        Set<GlobalRole> roles = request.getRoles() != null && !request.getRoles().isEmpty()
                ? request.getRoles() : Set.of(GlobalRole.EMPLOYEE);

        User user = User.builder()
                .email(request.getEmail())
                .employeeId(request.getEmployeeId())
                .fullName(request.getFullName())
                .userType(request.getUserType())
                .status(UserStatus.ACTIVE)
                .roles(roles)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        user = userRepository.save(user);
        log.info("Created user: {}", user.getEmail());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getByEmployeeId(String employeeId) {
        User user = userRepository.findByEmployeeIdAndDeletedFalse(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "employeeId", employeeId));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        User user = userRepository.findById(id)
                .filter(u -> !Boolean.TRUE.equals(u.getDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse updateProfile(UUID userId, UserUpdateRequest request, String updatedBy) {
        User user = userRepository.findById(userId)
                .filter(u -> !Boolean.TRUE.equals(u.getDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        userMapper.updateEntity(user, request);
        user.setUpdatedBy(updatedBy);
        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse updateUserByHr(UUID userId, UserUpdateRequest request, String updatedBy) {
        User user = userRepository.findById(userId)
                .filter(u -> !Boolean.TRUE.equals(u.getDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        userMapper.updateEntity(user, request);
        user.setUpdatedBy(updatedBy);
        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> listUsersHr(String search, UserType userType, UserStatus status, Pageable pageable) {
        return userRepository.findAllFiltered(search, userType, status, pageable)
                .map(userMapper::toResponse);
    }
}
