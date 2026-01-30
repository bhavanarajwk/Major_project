package com.webknot.webtrak.auth.service.impl;

import com.webknot.webtrak.auth.config.JwtProperties;
import com.webknot.webtrak.auth.config.JwtUtil;
import com.webknot.webtrak.auth.dto.LoginRequest;
import com.webknot.webtrak.auth.dto.LoginResponse;
import com.webknot.webtrak.auth.dto.RegisterCredentialsRequest;
import com.webknot.webtrak.auth.entity.AuthUser;
import com.webknot.webtrak.auth.entity.GlobalRole;
import com.webknot.webtrak.auth.entity.UserStatus;
import com.webknot.webtrak.auth.exception.BadRequestException;
import com.webknot.webtrak.auth.exception.ResourceNotFoundException;
import com.webknot.webtrak.auth.exception.UnauthorizedException;
import com.webknot.webtrak.auth.repository.AuthUserRepository;
import com.webknot.webtrak.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    @Override
    public LoginResponse login(LoginRequest request) {
        AuthUser user = authUserRepository.findByEmailAndDeletedFalse(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new UnauthorizedException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId().toString(), user.getEmail(), user.getRoles());
        Set<String> roles = user.getRoles().stream().map(Enum::name).collect(Collectors.toSet());

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtProperties.getExpirationMs() / 1000)
                .email(user.getEmail())
                .roles(roles)
                .userId(user.getId().toString())
                .build();
    }

    @Override
    public UUID registerCredentials(RegisterCredentialsRequest request, String createdBy) {
        if (authUserRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw new BadRequestException("User with email already exists: " + request.getEmail());
        }

        Set<GlobalRole> roles = new HashSet<>();
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            for (String r : request.getRoles()) {
                try {
                    roles.add(GlobalRole.valueOf(r));
                } catch (IllegalArgumentException ignored) {
                    // skip invalid role
                }
            }
        }
        if (roles.isEmpty()) {
            roles.add(GlobalRole.EMPLOYEE);
        }

        AuthUser user = AuthUser.builder()
                .email(request.getEmail())
                .employeeId(request.getEmployeeId())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .status(UserStatus.ACTIVE)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        user = authUserRepository.save(user);
        log.info("Registered credentials for email: {}", request.getEmail());
        return user.getId();
    }

    @Override
    public void validateToken(String token) {
        if (jwtUtil.parseToken(token) == null) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }
}
