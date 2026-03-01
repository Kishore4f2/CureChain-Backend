package com.curechain.service.impl;

import com.curechain.entity.RefreshToken;
import com.curechain.entity.User;
import com.curechain.repository.RefreshTokenRepository;
import com.curechain.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    /** Refresh token validity: 7 days in milliseconds (604800000 ms) */
    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshTokenDurationMs;

    @Override
    @Transactional
    public RefreshToken generateRefreshToken(User user) {
        // Revoke all previous tokens for this user (token rotation)
        refreshTokenRepository.revokeAllUserTokens(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token not found: " + token));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked. Please log in again.");
        }

        if (refreshToken.getExpiryDate().compareTo(Instant.now()) < 0) {
            // Auto-revoke expired tokens
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new RuntimeException("Refresh token has expired. Please log in again.");
        }

        return refreshToken;
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.revokeAllUserTokens(user);
    }

    @Override
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }
}
