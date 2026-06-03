package com.analyzer.airesume.service;

import com.analyzer.airesume.dto.request.LoginRequest;
import com.analyzer.airesume.dto.request.RegisterRequest;
import com.analyzer.airesume.dto.response.JwtAuthenticationResponse;

public interface AuthService {
    JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest);
    void registerUser(RegisterRequest registerRequest);
}
