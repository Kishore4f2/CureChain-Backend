package com.curechain.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Actuator health indicator for Pinata IPFS cloud.
 *
 * Checks connectivity by calling the Pinata data usage endpoint:
 * GET https://api.pinata.cloud/data/userPinnedDataTotal
 *
 * Returns UP if the API responds 2xx, DOWN otherwise.
 * Exposed at /actuator/health and /actuator/health/ipfs
 */
@Slf4j
@Component("ipfs")
public class IpfsHealthIndicator implements HealthIndicator {

    private static final String PINATA_HEALTH_URL = "https://api.pinata.cloud/data/userPinnedDataTotal";

    private final RestTemplate restTemplate;
    private final String pinataApiKey;
    private final String pinataSecretApiKey;

    public IpfsHealthIndicator(
            RestTemplate restTemplate,
            @Value("${pinata.api-key}") String pinataApiKey,
            @Value("${pinata.secret-api-key}") String pinataSecretApiKey) {
        this.restTemplate = restTemplate;
        this.pinataApiKey = pinataApiKey;
        this.pinataSecretApiKey = pinataSecretApiKey;
    }

    @Override
    public Health health() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("pinata_api_key", pinataApiKey);
            headers.set("pinata_secret_api_key", pinataSecretApiKey);

            ResponseEntity<String> response = restTemplate.exchange(
                    PINATA_HEALTH_URL,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("[Health] Pinata cloud IPFS is reachable");
                return Health.up()
                        .withDetail("provider", "Pinata Cloud")
                        .withDetail("endpoint", PINATA_HEALTH_URL)
                        .build();
            }

            return Health.down()
                    .withDetail("provider", "Pinata Cloud")
                    .withDetail("status", response.getStatusCode().toString())
                    .build();

        } catch (Exception e) {
            log.debug("[Health] Pinata IPFS unreachable: {}", e.getMessage());
            return Health.down()
                    .withDetail("provider", "Pinata Cloud")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
