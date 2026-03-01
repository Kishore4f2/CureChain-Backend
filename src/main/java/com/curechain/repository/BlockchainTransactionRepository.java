package com.curechain.repository;

import com.curechain.entity.BlockchainTransaction;
import com.curechain.entity.BlockchainTransactionStatus;
import com.curechain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlockchainTransactionRepository extends JpaRepository<BlockchainTransaction, Long> {

    /** All blockchain transactions associated with a patient */
    List<BlockchainTransaction> findByPatientOrderByTimestampDesc(User patient);

    /** All blockchain transactions a doctor was involved in */
    List<BlockchainTransaction> findByDoctorOrderByTimestampDesc(User doctor);

    /** Transactions filtered by status (e.g., all FAILED for alerting) */
    List<BlockchainTransaction> findByStatus(BlockchainTransactionStatus status);
}
