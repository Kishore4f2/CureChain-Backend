package com.curechain.dto;

import com.curechain.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for User data.
 * NOTE: Password is intentionally excluded from this DTO
 * to prevent accidental exposure in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String name;
    private String email;
    // password field is intentionally omitted
    private Role role;
    private String walletAddress;
}
