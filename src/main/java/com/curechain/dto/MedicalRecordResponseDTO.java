package com.curechain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for MedicalRecord data.
 * Exposes safe, read-only fields. Raw IPFS hashes are
 * included for display, but internal patient data is
 * only exposed as non-sensitive fields (name, not ID).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordResponseDTO {
    private Long id;
    private String fileName;
    private String description;
    private String ipfsHash;
    private LocalDateTime uploadDate;
    // Exposes patient name only, not the full User object
    private String patientName;
    private String patientEmail;
}
