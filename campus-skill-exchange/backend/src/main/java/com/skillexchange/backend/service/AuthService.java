package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.auth.ChangePasswordRequest;
import com.skillexchange.backend.dto.auth.JwtAuthResponse;
import com.skillexchange.backend.dto.auth.LoginRequest;
import com.skillexchange.backend.dto.auth.RegisterRequest;
import com.skillexchange.backend.dto.user.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    JwtAuthResponse login(LoginRequest request);

    JwtAuthResponse refreshToken(String refreshToken);

    void logout(Long userId);

    void changePassword(Long userId, ChangePasswordRequest request);
}
