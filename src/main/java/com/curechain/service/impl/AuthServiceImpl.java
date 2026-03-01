package com.curechain.service.impl;

import com.curechain.dto.AuthResponse;
import com.curechain.dto.EntityMapper;
import com.curechain.dto.LoginRequestDTO;
import com.curechain.dto.RegisterRequestDTO;
import com.curechain.entity.RefreshToken;
import com.curechain.entity.User;
import com.curechain.exception.ResourceNotFoundException;
import com.curechain.repository.UserRepository;
import com.curechain.service.AuthService;
import com.curechain.service.JwtService;
import com.curechain.service.LoginAttemptService;
import com.curechain.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final TokenService tokenService;
        private final EntityMapper entityMapper;
        private final LoginAttemptService loginAttemptService;

        @Override
        @Transactional
        public AuthResponse register(RegisterRequestDTO request) {
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                        throw new RuntimeException("Error: Email already in use!");
                }

                User user = entityMapper.toUser(request, passwordEncoder.encode(request.getPassword()));
                userRepository.save(user);

                return AuthResponse.builder()
                                .message("User registered successfully! Please login to get your tokens.")
                                .build();
        }

        @Override
        @Transactional
        public AuthResponse login(LoginRequestDTO request) {
                String email = request.getEmail();

                // 1. Check if account is currently locked before attempting authentication
                if (loginAttemptService.isLocked(email)) {
                        throw new LockedException(
                                        "Account is temporarily locked due to too many failed login attempts. "
                                                        + "Please try again later.");
                }

                try {
                        // 2. Attempt authentication
                        authenticationManager.authenticate(
                                        new UsernamePasswordAuthenticationToken(email, request.getPassword()));

                        // 3. Successful login — clear failure counter
                        loginAttemptService.loginSucceeded(email);

                } catch (BadCredentialsException e) {
                        // 4. Failed login — increment counter (may lock the account)
                        loginAttemptService.loginFailed(email);
                        // Re-throw so GlobalExceptionHandler returns 401
                        throw e;
                }

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                // 5. Generate short-lived JWT access token (15 min)
                String accessToken = jwtService.generateToken(user);

                // 6. Generate long-lived opaque refresh token (7 days), stored in DB
                RefreshToken refreshToken = tokenService.generateRefreshToken(user);

                return AuthResponse.builder()
                                .message("Login successful!")
                                .accessToken(accessToken)
                                .refreshToken(refreshToken.getToken())
                                .build();
        }
}
