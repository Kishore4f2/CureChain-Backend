package com.curechain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String message;
    /** Short-lived JWT access token (15 minutes) */
    private String accessToken;
    /** Long-lived opaque refresh token (7 days), stored in DB */
    private String refreshToken;
}
