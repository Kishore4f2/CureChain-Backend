package com.curechain.service;

import com.curechain.entity.SmartContractMetadata;

import java.util.List;

public interface ContractManagerService {

    /**
     * Return the currently active smart contract.
     * Throws {@code RuntimeException} if no contract is marked active.
     */
    SmartContractMetadata getActiveContract();

    /**
     * Register a new contract version in the database.
     * Does NOT automatically make it active.
     *
     * @param version         semantic version string (e.g., "2.0.0")
     * @param contractAddress Ethereum address (0x...)
     * @param abiJson         ABI JSON for the contract
     * @param description     human-readable changelog
     * @param deployedBy      email / identifier of the admin who deployed it
     */
    SmartContractMetadata registerContract(String version,
            String contractAddress,
            String abiJson,
            String description,
            String deployedBy);

    /**
     * Make the contract with the given version the active one.
     * Atomically deactivates all others first.
     *
     * @param version the version string to activate
     * @return the newly activated contract
     */
    SmartContractMetadata setActiveContract(String version);

    /**
     * Roll back to the previous active contract by version string.
     * Convenience wrapper around {@code setActiveContract(version)}.
     */
    SmartContractMetadata rollbackTo(String version);

    /** List all registered contract versions newest-first */
    List<SmartContractMetadata> listAllContracts();
}
