package com.curechain.service.impl;

import com.curechain.entity.SmartContractMetadata;
import com.curechain.repository.SmartContractMetadataRepository;
import com.curechain.service.ContractManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages the lifecycle of deployed CureChain smart contracts.
 *
 * Thread-safety: contract switching is wrapped in a transaction so
 * deactivateAll() + activate() are atomic at the DB level. The backend
 * always reads the active contract directly from the DB, so no in-memory
 * cache is needed.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContractManagerServiceImpl implements ContractManagerService {

    private final SmartContractMetadataRepository contractRepository;

    @Override
    public SmartContractMetadata getActiveContract() {
        return contractRepository.findByActiveTrue()
                .orElseThrow(() -> new RuntimeException(
                        "No active smart contract is configured. " +
                                "Please register and activate a contract via the Admin API."));
    }

    @Override
    @Transactional
    public SmartContractMetadata registerContract(String version,
            String contractAddress,
            String abiJson,
            String description,
            String deployedBy) {
        // Prevent duplicate version registration
        if (contractRepository.findByVersion(version).isPresent()) {
            throw new RuntimeException("A contract with version '" + version + "' already exists.");
        }

        SmartContractMetadata contract = SmartContractMetadata.builder()
                .version(version)
                .contractAddress(contractAddress)
                .abiJson(abiJson)
                .description(description)
                .deployedBy(deployedBy)
                .deployedAt(LocalDateTime.now())
                .active(false)
                .build();

        SmartContractMetadata saved = contractRepository.save(contract);
        log.info("[ContractManager] Registered contract v{} at address {} by {}",
                version, contractAddress, deployedBy);
        return saved;
    }

    @Override
    @Transactional
    public SmartContractMetadata setActiveContract(String version) {
        SmartContractMetadata target = contractRepository.findByVersion(version)
                .orElseThrow(() -> new RuntimeException(
                        "Contract version '" + version + "' not found. Register it first."));

        // Atomically deactivate all, then activate the target
        contractRepository.deactivateAll();
        target.setActive(true);
        SmartContractMetadata activated = contractRepository.save(target);

        log.info("[ContractManager] Active contract switched to v{} ({}) ",
                version, target.getContractAddress());
        return activated;
    }

    @Override
    @Transactional
    public SmartContractMetadata rollbackTo(String version) {
        log.warn("[ContractManager] Rollback requested to contract v{}", version);
        return setActiveContract(version); // same logic, different semantic intent
    }

    @Override
    public List<SmartContractMetadata> listAllContracts() {
        return contractRepository.findAllByOrderByDeployedAtDesc();
    }
}
