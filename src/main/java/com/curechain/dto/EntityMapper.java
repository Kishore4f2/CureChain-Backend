package com.curechain.dto;

import com.curechain.entity.AccessRequest;
import com.curechain.entity.AuditLog;
import com.curechain.entity.MedicalRecord;
import com.curechain.entity.User;
import org.springframework.stereotype.Component;

/**
 * Manual mapper for converting JPA Entities to their corresponding DTOs.
 *
 * Design rationale: Manual mapping is preferred here over MapStruct to
 * maintain full control over which fields are exposed (e.g., intentionally
 * omitting password from UserResponseDTO) and to keep the build configuration
 * simple without an additional annotation processor.
 */
@Component
public class EntityMapper {

    // ─── User ─────────────────────────────────────────────────────────────────

    /** Map User entity → UserResponseDTO (password excluded) */
    public UserResponseDTO toUserResponseDTO(User user) {
        if (user == null)
            return null;
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                // password intentionally not mapped
                .role(user.getRole())
                .walletAddress(user.getWalletAddress())
                .build();
    }

    /**
     * Map RegisterRequestDTO → User entity.
     * Password encoding is the caller's responsibility.
     */
    public User toUser(RegisterRequestDTO dto, String encodedPassword) {
        if (dto == null)
            return null;
        return User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(encodedPassword)
                .role(dto.getRole())
                .walletAddress(dto.getWalletAddress())
                .build();
    }

    // ─── MedicalRecord ────────────────────────────────────────────────────────

    /** Map MedicalRecord entity → MedicalRecordResponseDTO */
    public MedicalRecordResponseDTO toMedicalRecordResponseDTO(MedicalRecord record) {
        if (record == null)
            return null;
        return MedicalRecordResponseDTO.builder()
                .id(record.getId())
                .fileName(record.getFileName())
                .description(record.getDescription())
                .ipfsHash(record.getIpfsHash())
                .uploadDate(record.getUploadDate())
                .patientName(record.getPatient() != null ? record.getPatient().getName() : null)
                .patientEmail(record.getPatient() != null ? record.getPatient().getEmail() : null)
                .build();
    }

    // ─── AccessRequest ────────────────────────────────────────────────────────

    /** Map AccessRequest entity → AccessRequestResponseDTO */
    public AccessRequestResponseDTO toAccessRequestResponseDTO(AccessRequest request) {
        if (request == null)
            return null;
        return AccessRequestResponseDTO.builder()
                .id(request.getId())
                .doctorName(request.getDoctor() != null ? request.getDoctor().getName() : null)
                .doctorEmail(request.getDoctor() != null ? request.getDoctor().getEmail() : null)
                .patientName(request.getPatient() != null ? request.getPatient().getName() : null)
                .patientEmail(request.getPatient() != null ? request.getPatient().getEmail() : null)
                .status(request.getStatus())
                .requestDate(request.getRequestDate())
                .build();
    }

    // ─── AuditLog ─────────────────────────────────────────────────────────────

    /** Map AuditLog entity → AuditLogResponseDTO */
    public AuditLogResponseDTO toAuditLogResponseDTO(AuditLog log) {
        if (log == null)
            return null;
        return AuditLogResponseDTO.builder()
                .id(log.getId())
                .userEmail(log.getUserEmail())
                .action(log.getAction())
                .status(log.getStatus())
                .details(log.getDetails())
                .timestamp(log.getTimestamp())
                .build();
    }
}
