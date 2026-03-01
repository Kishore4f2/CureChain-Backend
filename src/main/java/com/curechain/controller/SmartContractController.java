package com.curechain.controller;

import com.curechain.dto.ApiResponse;
import com.curechain.dto.RegisterContractRequestDTO;
import com.curechain.dto.SmartContractResponseDTO;
import com.curechain.entity.SmartContractMetadata;
import com.curechain.service.ContractManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/contracts")
@RequiredArgsConstructor
@Tag(name = "Smart Contract Management", description = "Admin-only endpoints for registering and switching smart contract versions")
public class SmartContractController {

    private final ContractManagerService contractManagerService;

    @Operation(summary = "List all registered contract versions (newest first)")
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<List<SmartContractResponseDTO>>> listAll() {
        List<SmartContractResponseDTO> contracts = contractManagerService.listAllContracts()
                .stream()
                .map(SmartContractResponseDTO::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Contracts retrieved", contracts));
    }

    @Operation(summary = "Get the currently active smart contract")
    @GetMapping("/active")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_USERS')")
    public ResponseEntity<ApiResponse<SmartContractResponseDTO>> getActive() {
        SmartContractResponseDTO dto = SmartContractResponseDTO.from(
                contractManagerService.getActiveContract());
        return ResponseEntity.ok(ApiResponse.success("Active contract retrieved", dto));
    }

    @Operation(summary = "Register a new contract version (does not activate it)")
    @PostMapping("/register")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<SmartContractResponseDTO>> register(
            @Valid @RequestBody RegisterContractRequestDTO request,
            Authentication auth) {

        SmartContractMetadata saved = contractManagerService.registerContract(
                request.getVersion(),
                request.getContractAddress(),
                request.getAbiJson(),
                request.getDescription(),
                auth.getName()); // record which admin registered it

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Contract v" + request.getVersion() + " registered successfully",
                        SmartContractResponseDTO.from(saved)));
    }

    @Operation(summary = "Activate a specific contract version (atomically deactivates the current one)")
    @PutMapping("/activate/{version}")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<SmartContractResponseDTO>> activate(
            @PathVariable String version) {

        SmartContractMetadata activated = contractManagerService.setActiveContract(version);
        return ResponseEntity.ok(ApiResponse.success(
                "Contract v" + version + " is now active",
                SmartContractResponseDTO.from(activated)));
    }

    @Operation(summary = "Roll back to a specific contract version", description = "Equivalent to activating that version; provided as a semantic alias for rollback scenarios.")
    @PutMapping("/rollback/{version}")
    @PreAuthorize("hasAuthority('ADMIN_MANAGE_USERS')")
    public ResponseEntity<ApiResponse<SmartContractResponseDTO>> rollback(
            @PathVariable String version) {

        SmartContractMetadata rolled = contractManagerService.rollbackTo(version);
        return ResponseEntity.ok(ApiResponse.success(
                "Rolled back to contract v" + version,
                SmartContractResponseDTO.from(rolled)));
    }
}
