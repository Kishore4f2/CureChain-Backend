package com.curechain.service.impl;

import com.curechain.entity.User;
import com.curechain.repository.UserRepository;
import com.curechain.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final UserRepository userRepository;

    /** Number of consecutive failures before locking the account */
    @Value("${security.login.max-attempts:5}")
    private int maxAttempts;

    /** Lock duration in minutes after exceeding max failures */
    @Value("${security.login.lock-duration-minutes:15}")
    private int lockDurationMinutes;

    @Override
    @Transactional
    public void loginFailed(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            int newCount = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(newCount);

            if (newCount >= maxAttempts) {
                user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
                log.warn("[Security] Account LOCKED for '{}' after {} failed attempts. Locked until: {}",
                        email, newCount, user.getAccountLockedUntil());
            } else {
                log.warn("[Security] Failed login attempt {}/{} for '{}'", newCount, maxAttempts, email);
            }

            userRepository.save(user);
        });
    }

    @Override
    @Transactional
    public void loginSucceeded(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.getFailedLoginAttempts() > 0 || user.getAccountLockedUntil() != null) {
                user.setFailedLoginAttempts(0);
                user.setAccountLockedUntil(null);
                userRepository.save(user);
                log.info("[Security] Login attempt counter reset for '{}'", email);
            }
        });
    }

    @Override
    public boolean isLocked(String email) {
        return userRepository.findByEmail(email)
                .map(user -> user.getAccountLockedUntil() != null
                        && LocalDateTime.now().isBefore(user.getAccountLockedUntil()))
                .orElse(false);
    }
}
