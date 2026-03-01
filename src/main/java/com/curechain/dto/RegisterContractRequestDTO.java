package com.curechain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterContractRequestDTO {

    @NotBlank(message = "Version is required (e.g., 1.0.0)")
    @Pattern(regexp = "\\d+\\.\\d+\\.\\d+", message = "Version must follow semantic versioning (e.g., 1.0.0)")
    private String version;

    @NotBlank(message = "Contract address is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Contract address must be a valid Ethereum address (0x...)")
    private String contractAddress;

    /** Optional ABI JSON string */
    private String abiJson;

    /** Optional human-readable description of changes in this version */
    private String description;
}
