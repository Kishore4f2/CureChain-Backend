package com.curechain.service;

import com.curechain.dto.MedicalRecordResponseDTO;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface PatientService {
    String uploadRecord(MultipartFile file, String description) throws Exception;

    String approveAccess(Long requestId) throws Exception;

    List<MedicalRecordResponseDTO> getPatientRecords();
}
