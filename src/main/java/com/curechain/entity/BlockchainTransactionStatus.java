package com.curechain.entity;

/**
 * Represents the result status of a blockchain transaction.
 */
public enum BlockchainTransactionStatus {
    /** Transaction has been submitted but not yet confirmed */
    PENDING,
    /** Transaction was confirmed on-chain */
    SUCCESS,
    /** Transaction failed or was reverted */
    FAILED
}
