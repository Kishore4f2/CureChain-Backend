package com.curechain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Stores metadata for every deployed version of the CureChain smart contract.
 *
 * Only ONE contract can be active at a time (active = true).
 * The active contract is resolved at runtime by {@code ContractManagerService},
 * allowing zero-downtime contract upgrades without redeploying the backend.
 */
@Entity
@Table(name = "smart_contract_metadata", indexes = {
        @Index(name = "idx_scm_active", columnList = "active"),
        @Index(name = "idx_scm_version", columnList = "version", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SmartContractMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Semantic version of the contract (e.g., "1.0.0", "2.1.3").
     * Must be unique across all deployed versions.
     */
    @Column(nullable = false, unique = true, length = 20)
    private String version;

    /**
     * Ethereum contract address (0x-prefixed, 42 chars).
     */
    @Column(name = "contract_address", nullable = false, length = 42)
    private String contractAddress;

    /**
     * ABI JSON string for calling contract methods.
     * Stored as TEXT to accommodate large ABI documents.
     */
    @Column(name = "abi_json", columnDefinition = "TEXT")
    private String abiJson;

    /**
     * Human-readable description of what changed in this version.
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * When true, this contract is the one the backend will use for all calls.
     * Managed exclusively through
     * {@code ContractManagerService.setActiveContract()}.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean active = false;

    /** UTC timestamp when this contract was registered */
    @Column(name = "deployed_at", nullable = false)
    private LocalDateTime deployedAt;

    /** Who deployed/registered this contract version */
    @Column(name = "deployed_by", length = 100)
    private String deployedBy;

    @PrePersist
    protected void onCreate() {
        if (deployedAt == null) {
            deployedAt = LocalDateTime.now();
        }
    }
}
