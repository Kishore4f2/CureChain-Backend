package com.curechain.controller;

import com.curechain.dto.*;
import com.curechain.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin API", description = "Administrative endpoints — requires Admin role")
public class AdminController {

    private final AdminService adminService;

    @Operation(summary = "Admin dashboard entry point")
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_USERS')")
    public ResponseEntity<ApiResponse<String>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard", "Welcome, Admin!"));
    }

    @Operation(summary = "List all registered users in the system")
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_USERS')")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getUsers() {
        List<UserResponseDTO> users = adminService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @Operation(summary = "View all medical records across all patients")
    @GetMapping("/records")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_ALL_RECORDS')")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getAllRecords() {
        List<MedicalRecordResponseDTO> records = adminService.getAllMedicalRecords();
        return ResponseEntity.ok(ApiResponse.success("Records retrieved", records));
    }

    @Operation(summary = "View all access requests across all patients and doctors")
    @GetMapping("/access-requests")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_ALL_RECORDS')")
    public ResponseEntity<ApiResponse<List<AccessRequestResponseDTO>>> getAccessRequests() {
        List<AccessRequestResponseDTO> requests = adminService.getAllAccessRequests();
        return ResponseEntity.ok(ApiResponse.success("Access requests retrieved", requests));
    }

    @Operation(summary = "View full audit log")
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAuthority('ADMIN_VIEW_AUDIT_LOGS')")
    public ResponseEntity<ApiResponse<List<AuditLogResponseDTO>>> getAuditLogs() {
        List<AuditLogResponseDTO> logs = adminService.getAuditLogs();
        return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved", logs));
    }
}
