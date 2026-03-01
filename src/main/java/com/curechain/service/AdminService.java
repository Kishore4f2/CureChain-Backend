package com.curechain.service;

import com.curechain.dto.AccessRequestResponseDTO;
import com.curechain.dto.AuditLogResponseDTO;
import com.curechain.dto.MedicalRecordResponseDTO;
import com.curechain.dto.UserResponseDTO;

import java.util.List;

/**
 * Service contract for admin operations.
 * Admins can list all users, all records, all access requests, and audit logs.
 */
public interface AdminService {

    /** List all registered users (passwords excluded via DTO) */
    List<UserResponseDTO> getAllUsers();

    /** List all medical records across all patients */
    List<MedicalRecordResponseDTO> getAllMedicalRecords();

    /** List all access requests (for auditing) */
    List<AccessRequestResponseDTO> getAllAccessRequests();

    /** List all audit log entries */
    List<AuditLogResponseDTO> getAuditLogs();
}
