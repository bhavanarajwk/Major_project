package com.webknot.webtrak.auth.service;

import com.webknot.webtrak.auth.dto.LoginRequest;
import com.webknot.webtrak.auth.dto.LoginResponse;
import com.webknot.webtrak.auth.dto.RegisterCredentialsRequest;

import java.util.UUID;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UUID registerCredentials(RegisterCredentialsRequest request, String createdBy);

    void validateToken(String token);
}
