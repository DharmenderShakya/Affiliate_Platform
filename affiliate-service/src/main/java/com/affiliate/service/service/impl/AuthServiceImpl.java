package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.LoginRequest;
import com.affiliate.service.dto.request.RefreshTokenRequest;
import com.affiliate.service.dto.request.RegisterRequest;
import com.affiliate.service.dto.response.AuthResponse;
import com.affiliate.service.dto.response.UserSummaryResponse;
import com.affiliate.service.entity.RefreshToken;
import com.affiliate.service.entity.Role;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.EmailAlreadyExistsException;
import com.affiliate.service.exception.InvalidCredentialsException;
import com.affiliate.service.exception.InvalidRefreshTokenException;
import com.affiliate.service.mapper.UserMapper;
import com.affiliate.service.repository.RefreshTokenRepository;
import com.affiliate.service.repository.RoleRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.security.JwtProperties;
import com.affiliate.service.security.JwtTokenProvider;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE = "EDITOR";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final UserMapper userMapper;

    @Override
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "Default role '" + DEFAULT_ROLE + "' is not configured"));

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .phone(request.phone())
                .build();
        user.addRole(defaultRole);

        User savedUser = userRepository.save(user);

        return issueTokens(savedUser);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword()) || !user.isActive()) {
            throw new InvalidCredentialsException();
        }

        return issueTokens(user);
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not recognized"));

        if (storedToken.isRevoked()) {
            throw new InvalidRefreshTokenException("Refresh token has been revoked");
        }

        if (storedToken.isExpired()) {
            refreshTokenRepository.delete(storedToken);
            throw new InvalidRefreshTokenException("Refresh token has expired");
        }

        User user = storedToken.getUser();

        // rotate on use: the consumed token is single-use
        refreshTokenRepository.delete(storedToken);

        return issueTokens(user);
    }

    @Override
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(refreshTokenRepository::delete);
    }

    private AuthResponse issueTokens(User user) {
        UserPrincipal principal = UserPrincipal.from(user);

        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshTokenValue = jwtTokenProvider.generateRefreshTokenValue();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenValue)
                .user(user)
                .expiryDate(Instant.now().plusMillis(jwtProperties.refreshTokenExpirationMs()))
                .build();
        refreshTokenRepository.save(refreshToken);

        UserSummaryResponse summary = userMapper.toSummary(user);

        return AuthResponse.of(accessToken, refreshTokenValue, jwtProperties.accessTokenExpirationMs(), summary);
    }
}
