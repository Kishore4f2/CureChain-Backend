package com.curechain.controller;

import com.curechain.dto.ApiResponse;
import com.curechain.dto.MedicalRecordResponseDTO;
import com.curechain.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
@Tag(name = "Patient API", description = "Endpoints for medical record management and access control")
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('PATIENT_VIEW_RECORDS') or hasAuthority('ADMIN_VIEW_ALL_RECORDS')")
    public String getDashboard() {
        return "Welcome to the Patient Dashboard!";
    }

    @Operation(summary = "Upload medical record to IPFS and store database reference")
    @PostMapping("/upload-record")
    @PreAuthorize("hasAuthority('PATIENT_UPLOAD_RECORD')")
    public ResponseEntity<ApiResponse<String>> uploadRecord(
            @RequestParam("file") MultipartFile file,
            @RequestParam("description") String description) throws Exception {
        String ipfsHash = patientService.uploadRecord(file, description);
        return ResponseEntity.ok(ApiResponse.success("Medical record uploaded successfully", ipfsHash));
    }

    @Operation(summary = "Approve a doctor's access request and grant Ethereum permission")
    @PostMapping("/approve-access/{requestId}")
    @PreAuthorize("hasAuthority('PATIENT_APPROVE_ACCESS')")
    public ResponseEntity<ApiResponse<String>> approveAccess(@PathVariable Long requestId) throws Exception {
        String doctorName = patientService.approveAccess(requestId);
        return ResponseEntity.ok(ApiResponse.success("Access granted on-chain to doctor: " + doctorName, doctorName));
    }

    @Operation(summary = "Get all medical records for the authenticated patient")
    @GetMapping({ "/my-records", "/records" })
    @PreAuthorize("hasAuthority('PATIENT_VIEW_RECORDS') or hasAuthority('ADMIN_VIEW_ALL_RECORDS')")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> getRecords() {
        List<MedicalRecordResponseDTO> records = patientService.getPatientRecords();
        return ResponseEntity.ok(ApiResponse.success("Records retrieved successfully", records));
    }
}
