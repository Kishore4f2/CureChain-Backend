package com.curechain.dto;

import com.curechain.entity.BlockchainTransactionStatus;
import com.curechain.entity.SmartContractMetadata;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Safe response DTO for SmartContractMetadata.
 * ABI JSON is intentionally excluded from list responses to reduce payload
 * size.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmartContractResponseDTO {
    private Long id;
    private String version;
    private String contractAddress;
    private String description;
    private boolean active;
    private LocalDateTime deployedAt;
    private String deployedBy;

    public static SmartContractResponseDTO from(SmartContractMetadata contract) {
        return SmartContractResponseDTO.builder()
                .id(contract.getId())
                .version(contract.getVersion())
                .contractAddress(contract.getContractAddress())
                .description(contract.getDescription())
                .active(contract.isActive())
                .deployedAt(contract.getDeployedAt())
                .deployedBy(contract.getDeployedBy())
                .build();
    }
}
