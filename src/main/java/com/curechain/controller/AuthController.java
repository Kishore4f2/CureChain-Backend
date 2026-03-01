package com.curechain.controller;

import com.curechain.dto.ApiResponse;
import com.curechain.dto.AuthResponse;
import com.curechain.dto.LoginRequestDTO;
import com.curechain.dto.LogoutRequestDTO;
import com.curechain.dto.RefreshTokenRequestDTO;
import com.curechain.dto.RegisterRequestDTO;
import com.curechain.entity.RefreshToken;
import com.curechain.entity.User;
import com.curechain.service.AuthService;
import com.curechain.service.JwtService;
import com.curechain.service.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration, login, token refresh and logout")
public class AuthController {

        private final AuthService authService;
        private final TokenService tokenService;
        private final JwtService jwtService;

        @Operation(summary = "Register a new user (Patient, Doctor, or Admin)")
        @PostMapping("/register")
        public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequestDTO request) {
                AuthResponse response = authService.register(request);
                return ResponseEntity.ok(ApiResponse.success("User registered successfully", response));
        }

        @Operation(summary = "Authenticate user and return JWT access token + refresh token")
        @PostMapping("/login")
        public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequestDTO request) {
                AuthResponse response = authService.login(request);
                return ResponseEntity.ok(ApiResponse.success("Login successful", response));
        }

        @Operation(summary = "Refresh access token using a valid refresh token")
        @PostMapping("/refresh")
        public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
                        @Valid @RequestBody RefreshTokenRequestDTO request) {

                // Verify the refresh token (throws if invalid/expired/revoked)
                RefreshToken refreshToken = tokenService.verifyRefreshToken(request.getRefreshToken());
                User user = refreshToken.getUser();

                // Issue new access token
                String newAccessToken = jwtService.generateToken(user);

                // Token rotation: issue a new refresh token and revoke the old one
                RefreshToken newRefreshToken = tokenService.generateRefreshToken(user);

                AuthResponse response = AuthResponse.builder()
                                .message("Token refreshed successfully")
                                .accessToken(newAccessToken)
                                .refreshToken(newRefreshToken.getToken())
                                .build();

                return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
        }

        @Operation(summary = "Logout by revoking the refresh token")
        @PostMapping("/logout")
        public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequestDTO request) {
                tokenService.revokeToken(request.getRefreshToken());
                return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
        }
}
