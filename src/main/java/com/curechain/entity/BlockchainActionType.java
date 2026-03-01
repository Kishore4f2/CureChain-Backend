package com.curechain.entity;

/**
 * Represents the type of action performed on the blockchain.
 */
public enum BlockchainActionType {
    /** Patient uploads a medical record CID to the blockchain */
    ADD_RECORD,
    /** Patient grants a doctor access to their records on-chain */
    GRANT_ACCESS
}
