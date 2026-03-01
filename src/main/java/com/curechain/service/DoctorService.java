package com.curechain.service;

import com.curechain.dto.MedicalRecordResponseDTO;

import java.util.List;

public interface DoctorService {

    /** Request access to a patient's medical records. */
    void requestAccess(Long patientId);

    /**
     * View approved medical records of a specific patient.
     * Only allowed if the authenticated doctor has an APPROVED access request
     * for that patient.
     */
    List<MedicalRecordResponseDTO> viewPatientRecords(Long patientId);
}
