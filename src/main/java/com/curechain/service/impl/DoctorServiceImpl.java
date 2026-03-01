package com.curechain.service.impl;

import com.curechain.dto.EntityMapper;
import com.curechain.dto.MedicalRecordResponseDTO;
import com.curechain.exception.ResourceNotFoundException;
import com.curechain.entity.AccessRequest;
import com.curechain.entity.AccessRequestStatus;
import com.curechain.entity.User;
import com.curechain.repository.AccessRequestRepository;
import com.curechain.repository.MedicalRecordRepository;
import com.curechain.repository.UserRepository;
import com.curechain.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

        private final AccessRequestRepository accessRequestRepository;
        private final MedicalRecordRepository medicalRecordRepository;
        private final UserRepository userRepository;
        private final EntityMapper entityMapper;

        // ── Request Access ────────────────────────────────────────────────────────

        @Override
        public void requestAccess(Long patientId) {
                String email = SecurityContextHolder.getContext().getAuthentication().getName();
                User doctor = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Logged in doctor not found"));

                User patient = userRepository.findById(patientId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Patient not found with id: " + patientId));

                AccessRequest request = AccessRequest.builder()
                                .doctor(doctor)
                                .patient(patient)
                                .status(AccessRequestStatus.PENDING)
                                .build();

                accessRequestRepository.save(request);
        }

        // ── View Patient Records (requires APPROVED access) ───────────────────────

        @Override
        public List<MedicalRecordResponseDTO> viewPatientRecords(Long patientId) {
                String email = SecurityContextHolder.getContext().getAuthentication().getName();
                User doctor = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("Logged in doctor not found"));

                User patient = userRepository.findById(patientId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Patient not found with id: " + patientId));

                // Ensure this doctor has at least one APPROVED request for this patient
                List<AccessRequest> approvedRequests = accessRequestRepository
                                .findByDoctorAndStatus(doctor, AccessRequestStatus.APPROVED);

                boolean hasAccess = approvedRequests.stream()
                                .anyMatch(r -> r.getPatient().getId().equals(patientId));

                if (!hasAccess) {
                        throw new AccessDeniedException(
                                        "Access denied: You do not have approved access to patient records for patient id "
                                                        + patientId);
                }

                return medicalRecordRepository.findByPatientId(patientId).stream()
                                .map(entityMapper::toMedicalRecordResponseDTO)
                                .collect(Collectors.toList());
        }
}
