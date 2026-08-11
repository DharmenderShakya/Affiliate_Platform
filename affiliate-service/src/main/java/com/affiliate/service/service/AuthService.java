package com.affiliate.service.service;

import com.affiliate.service.dto.request.LoginRequest;
import com.affiliate.service.dto.request.RefreshTokenRequest;
import com.affiliate.service.dto.request.RegisterRequest;
import com.affiliate.service.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}
