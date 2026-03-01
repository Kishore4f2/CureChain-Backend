package com.curechain.controller;

import com.curechain.dto.ApiResponse;
import com.curechain.dto.MedicalRecordResponseDTO;
import com.curechain.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@Tag(name = "Doctor API", description = "Endpoints for requesting access to patient records and viewing approved records")
public class DoctorController {

    private final DoctorService doctorService;

    @Operation(summary = "Request access to a patient's medical records")
    @PostMapping("/request-access/{patientId}")
    @PreAuthorize("hasAuthority('DOCTOR_REQUEST_ACCESS')")
    public ResponseEntity<ApiResponse<String>> requestAccess(@PathVariable Long patientId) {
        doctorService.requestAccess(patientId);
        return ResponseEntity.ok(ApiResponse.success("Access request sent successfully", null));
    }

    @Operation(summary = "View medical records of a specific patient", description = "Returns all medical records of the given patient. "
            +
            "Requires an APPROVED access request from this doctor for that patient.")
    @GetMapping("/view-records/{patientId}")
    @PreAuthorize("hasAuthority('DOCTOR_VIEW_RECORDS')")
    public ResponseEntity<ApiResponse<List<MedicalRecordResponseDTO>>> viewPatientRecords(
            @PathVariable Long patientId) {
        List<MedicalRecordResponseDTO> records = doctorService.viewPatientRecords(patientId);
        return ResponseEntity.ok(ApiResponse.success("Patient records retrieved successfully", records));
    }
}
