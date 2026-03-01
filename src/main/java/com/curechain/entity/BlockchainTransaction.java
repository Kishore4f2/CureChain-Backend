package com.curechain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Audit log table for every blockchain interaction performed by CureChain.
 *
 * Every call to {@code BlockchainService.addRecord()} or
 * {@code BlockchainService.grantAccess()} creates a row in this table,
 * capturing the transaction hash, participants, action type, outcome, and
 * optional error message for debugging failed transactions.
 */
@Entity
@Table(name = "blockchain_transactions", indexes = {
        @Index(name = "idx_bctx_patient", columnList = "patient_id"),
        @Index(name = "idx_bctx_doctor", columnList = "doctor_id"),
        @Index(name = "idx_bctx_status", columnList = "status"),
        @Index(name = "idx_bctx_ts", columnList = "timestamp")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockchainTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * On-chain transaction hash returned by the Ethereum node.
     * Null when the transaction is still PENDING or when it FAILED before
     * reaching the network.
     */
    @Column(name = "tx_hash", length = 66)
    private String txHash;

    /** Patient whose data was involved in this transaction */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    /**
     * Doctor involved in the transaction.
     * Null for ADD_RECORD actions (no doctor participant).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private User doctor;

    /** Type of blockchain action performed */
    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private BlockchainActionType actionType;

    /** UTC timestamp of when this log entry was created */
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    /** Final outcome of the blockchain call */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    @Builder.Default
    private BlockchainTransactionStatus status = BlockchainTransactionStatus.PENDING;

    /**
     * Human-readable error message if the transaction failed.
     * Null for PENDING and SUCCESS states.
     */
    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
