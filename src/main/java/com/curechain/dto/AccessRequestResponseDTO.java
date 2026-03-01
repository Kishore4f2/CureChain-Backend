package com.curechain.dto;

import com.curechain.entity.AccessRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for AccessRequest.
 * Exposes doctor and patient as safe name/email pairs, not full User objects.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessRequestResponseDTO {
    private Long id;
    private String doctorName;
    private String doctorEmail;
    private String patientName;
    private String patientEmail;
    private AccessRequestStatus status;
    private LocalDateTime requestDate;
}
