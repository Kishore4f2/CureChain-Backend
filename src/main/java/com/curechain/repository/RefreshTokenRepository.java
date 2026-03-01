package com.curechain.repository;

import com.curechain.entity.RefreshToken;
import com.curechain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    /** Revoke all tokens for a user (e.g., on logout or security event) */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.user = :user AND rt.revoked = false")
    void revokeAllUserTokens(User user);

    /** Clean up expired or revoked tokens (for scheduled maintenance) */
    void deleteByRevokedTrueOrExpiryDateBefore(java.time.Instant now);
}
