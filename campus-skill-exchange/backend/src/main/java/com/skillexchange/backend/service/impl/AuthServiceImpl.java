package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.auth.ChangePasswordRequest;
import com.skillexchange.backend.dto.auth.JwtAuthResponse;
import com.skillexchange.backend.dto.auth.LoginRequest;
import com.skillexchange.backend.dto.auth.RegisterRequest;
import com.skillexchange.backend.dto.user.UserResponse;
import com.skillexchange.backend.entity.RefreshToken;
import com.skillexchange.backend.entity.StudentProfile;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.Role;
import com.skillexchange.backend.exception.BadRequestException;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.InvalidTokenException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.mapper.UserMapper;
import com.skillexchange.backend.repository.RefreshTokenRepository;
import com.skillexchange.backend.repository.StudentProfileRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.security.JwtTokenProvider;
import com.skillexchange.backend.security.UserPrincipal;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.STUDENT)
                .build();
        user = userRepository.save(user);

        StudentProfile profile = StudentProfile.builder()
                .user(user)
                .totalPoints(0)
                .build();
        studentProfileRepository.save(profile);

        auditLogService.log(user.getId(), AuditAction.USER_REGISTERED, "New account registered");

        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public JwtAuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshTokenValue = issueRefreshToken(principal.getId());

        auditLogService.log(principal.getId(), AuditAction.USER_LOGIN, "User logged in");

        return JwtAuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .userId(principal.getId())
                .fullName(principal.getFullName())
                .email(principal.getEmail())
                .role(principal.getRole())
                .build();
    }

    @Override
    @Transactional
    public JwtAuthResponse refreshToken(String refreshToken) {
        RefreshToken stored = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));

        if (stored.isRevoked() || stored.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Refresh token has expired or was revoked, please log in again");
        }

        User user = stored.getUser();
        UserPrincipal principal = UserPrincipal.create(user);
        String newAccessToken = jwtTokenProvider.generateAccessToken(principal);

        return JwtAuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @Override
    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.revokeAllForUser(userId);
        auditLogService.log(userId, AuditAction.USER_LOGOUT, "User logged out");
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllForUser(userId);
    }

    private String issueRefreshToken(Long userId) {
        User user = userRepository.getReferenceById(userId);
        String tokenValue = jwtTokenProvider.generateRefreshTokenValue();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(tokenValue)
                .expiryDate(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpirationMs() / 1000))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
        return tokenValue;
    }
}
