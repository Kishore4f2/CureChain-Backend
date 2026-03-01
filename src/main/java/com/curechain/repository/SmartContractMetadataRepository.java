package com.curechain.repository;

import com.curechain.entity.SmartContractMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SmartContractMetadataRepository extends JpaRepository<SmartContractMetadata, Long> {

    /** Returns the single active contract. There should always be at most one. */
    Optional<SmartContractMetadata> findByActiveTrue();

    /** Look up a specific version for validation or rollback */
    Optional<SmartContractMetadata> findByVersion(String version);

    /** All contracts ordered newest-first for admin listing */
    List<SmartContractMetadata> findAllByOrderByDeployedAtDesc();

    /** Deactivate all contracts atomically before activating a new one */
    @Modifying
    @Query("UPDATE SmartContractMetadata s SET s.active = false WHERE s.active = true")
    void deactivateAll();
}
