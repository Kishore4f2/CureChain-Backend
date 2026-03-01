package com.curechain.service;

import com.curechain.entity.RefreshToken;
import com.curechain.entity.User;

public interface TokenService {

    /** Generate a new opaque refresh token, persist it, and return the entity */
    RefreshToken generateRefreshToken(User user);

    /**
     * Validate and return a refresh token.
     * Throws {@code RuntimeException} if token is not found, revoked, or expired.
     */
    RefreshToken verifyRefreshToken(String token);

    /** Revoke all active refresh tokens for a given user (logout) */
    void revokeAllUserTokens(User user);

    /** Revoke a single refresh token by its token string */
    void revokeToken(String token);
}
