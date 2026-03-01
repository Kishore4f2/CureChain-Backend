package com.curechain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "wallet_address")
    private String walletAddress;

    // ── Account Lock Fields ───────────────────────────────────────────────────

    /**
     * Number of consecutive failed login attempts.
     * Reset to 0 on a successful login.
     */
    @Column(name = "failed_login_attempts", nullable = false)
    @Builder.Default
    private int failedLoginAttempts = 0;

    /**
     * UTC timestamp until which this account is locked.
     * Null means the account is not locked.
     * Automatically expires — no manual unlock needed.
     */
    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;

    // ── UserDetails Implementation ─────────────────────────────────────────────

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // Add the role itself (e.g., ROLE_PATIENT) — enables hasRole('PATIENT')
        authorities.add(new SimpleGrantedAuthority(role.name()));
        // Add each fine-grained permission — enables hasAuthority(...)
        role.getPermissions().stream()
                .map(permission -> new SimpleGrantedAuthority(permission.name()))
                .forEach(authorities::add);
        return authorities;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Returns false (locked) if accountLockedUntil is set and is still in the
     * future.
     * Returns true (unlocked) once the lock period has naturally expired.
     */
    @Override
    public boolean isAccountNonLocked() {
        if (accountLockedUntil == null)
            return true;
        return LocalDateTime.now().isAfter(accountLockedUntil);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
