package com.curechain.health;

import com.curechain.repository.SmartContractMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import java.math.BigInteger;

/**
 * Custom Actuator health indicator for the Ethereum / Blockchain node.
 *
 * Checks connectivity by calling {@code eth_blockNumber} (a cheap read call).
 * Also reports the currently active smart contract address from the database.
 * Exposed at: GET /actuator/health (included in composite)
 * GET /actuator/health/blockchain (standalone)
 */
@Slf4j
@Component("blockchain")
@RequiredArgsConstructor
public class BlockchainHealthIndicator implements HealthIndicator {

    private final SmartContractMetadataRepository contractRepository;

    @Value("${BLOCKCHAIN_URL:http://127.0.0.1:8545}")
    private String blockchainUrl;

    @Override
    public Health health() {
        try {
            Web3j web3j = Web3j.build(new HttpService(blockchainUrl));

            // Lightweight read: get the latest block number
            BigInteger blockNumber = web3j.ethBlockNumber().send().getBlockNumber();

            // Report active contract address if one is configured
            String activeContract = contractRepository.findByActiveTrue()
                    .map(c -> c.getContractAddress() + " (v" + c.getVersion() + ")")
                    .orElse("none configured");

            log.debug("[Health] Blockchain at {} — block: {}, contract: {}",
                    blockchainUrl, blockNumber, activeContract);

            web3j.shutdown();

            return Health.up()
                    .withDetail("url", blockchainUrl)
                    .withDetail("latestBlock", blockNumber.toString())
                    .withDetail("activeContract", activeContract)
                    .build();

        } catch (Exception e) {
            log.warn("[Health] Blockchain node at {} is UNREACHABLE — {}", blockchainUrl, e.getMessage());
            return Health.down()
                    .withDetail("url", blockchainUrl)
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
