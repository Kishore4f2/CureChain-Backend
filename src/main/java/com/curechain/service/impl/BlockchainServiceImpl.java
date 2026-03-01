package com.curechain.service.impl;

import com.curechain.entity.*;
import com.curechain.exception.ResourceNotFoundException;
import com.curechain.repository.BlockchainTransactionRepository;
import com.curechain.repository.UserRepository;
import com.curechain.service.BlockchainService;
import com.curechain.service.ContractManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Blockchain service that:
 * 1. Resolves the currently authenticated patient from the security context.
 * 2. Persists a PENDING BlockchainTransaction log row before every on-chain
 * call.
 * 3. Updates the row to SUCCESS (with txHash) or FAILED (with error message).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BlockchainServiceImpl implements BlockchainService {

    private final BlockchainTransactionRepository txRepository;
    private final UserRepository userRepository;
    private final ContractManagerService contractManagerService;

    @Value("${BLOCKCHAIN_URL:http://127.0.0.1:8545}")
    private String blockchainUrl;

    @Value("${PRIVATE_KEY:}")
    private String privateKey;

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void addRecord(String hash) throws Exception {
        User patient = resolveCurrentPatient();

        // 1. Persist a PENDING log entry before the call
        BlockchainTransaction tx = createPendingLog(patient, null, BlockchainActionType.ADD_RECORD);
        log.info("[Blockchain] ADD_RECORD — patient: {}, hash: {}, txId: {}", patient.getEmail(), hash, tx.getId());

        try {
            // 2. Perform the on-chain operation
            String txHash = executeAddRecord(hash);

            // 3. Update to SUCCESS
            updateSuccess(tx, txHash);
            log.info("[Blockchain] ADD_RECORD SUCCESS — txHash: {}, txId: {}", txHash, tx.getId());

        } catch (Exception e) {
            updateFailed(tx, e.getMessage());
            log.error("[Blockchain] ADD_RECORD FAILED — txId: {}, error: {}", tx.getId(), e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public void grantAccess(String doctorWalletAddress) throws Exception {
        User patient = resolveCurrentPatient();
        User doctor = userRepository.findByWalletAddress(doctorWalletAddress)
                .orElse(null); // Doctor lookup is best-effort; log the call regardless

        // 1. Persist a PENDING log entry
        BlockchainTransaction tx = createPendingLog(patient, doctor, BlockchainActionType.GRANT_ACCESS);
        log.info("[Blockchain] GRANT_ACCESS — patient: {}, doctorWallet: {}, txId: {}",
                patient.getEmail(), doctorWalletAddress, tx.getId());

        try {
            // 2. Perform the on-chain grant
            String txHash = executeGrantAccess(doctorWalletAddress);

            // 3. Update to SUCCESS
            updateSuccess(tx, txHash);
            log.info("[Blockchain] GRANT_ACCESS SUCCESS — txHash: {}, txId: {}", txHash, tx.getId());

        } catch (Exception e) {
            updateFailed(tx, e.getMessage());
            log.error("[Blockchain] GRANT_ACCESS FAILED — txId: {}, error: {}", tx.getId(), e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<String> getRecords(String patientAddress) throws Exception {
        // Read-only — no transaction logging needed
        return new ArrayList<>();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // On-chain execution stubs (replace with Web3j calls)
    // ─────────────────────────────────────────────────────────────────────────

    private String executeAddRecord(String hash) {
        // TODO: replace stub with actual Web3j smart contract invocation
        String activeAddress = contractManagerService.getActiveContract().getContractAddress();
        log.debug("[Blockchain] stub: executing addRecord({}) on contract {}", hash, activeAddress);
        return "0x" + "0".repeat(64); // stub txHash
    }

    private String executeGrantAccess(String doctorAddress) {
        // TODO: replace stub with actual Web3j smart contract invocation
        String activeAddress = contractManagerService.getActiveContract().getContractAddress();
        log.debug("[Blockchain] stub: executing grantAccess({}) on contract {}", doctorAddress, activeAddress);
        return "0x" + "0".repeat(64); // stub txHash
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private BlockchainTransaction createPendingLog(User patient, User doctor, BlockchainActionType action) {
        BlockchainTransaction tx = BlockchainTransaction.builder()
                .patient(patient)
                .doctor(doctor)
                .actionType(action)
                .status(BlockchainTransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .build();
        return txRepository.save(tx);
    }

    private void updateSuccess(BlockchainTransaction tx, String txHash) {
        tx.setTxHash(txHash);
        tx.setStatus(BlockchainTransactionStatus.SUCCESS);
        txRepository.save(tx);
    }

    private void updateFailed(BlockchainTransaction tx, String errorMsg) {
        tx.setStatus(BlockchainTransactionStatus.FAILED);
        tx.setErrorMessage(errorMsg != null
                ? errorMsg.substring(0, Math.min(errorMsg.length(), 500))
                : "Unknown error");
        txRepository.save(tx);
    }

    /**
     * Resolve the currently authenticated User from the security context.
     * Blockchain calls must always be made by an authenticated patient.
     */
    private User resolveCurrentPatient() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + email));
    }
}
