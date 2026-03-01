package com.curechain.service.impl;

import com.curechain.dto.EntityMapper;
import com.curechain.dto.MedicalRecordResponseDTO;
import com.curechain.exception.ResourceNotFoundException;
import com.curechain.entity.AccessRequest;
import com.curechain.entity.AccessRequestStatus;
import com.curechain.entity.MedicalRecord;
import com.curechain.entity.User;
import com.curechain.repository.AccessRequestRepository;
import com.curechain.repository.MedicalRecordRepository;
import com.curechain.repository.UserRepository;
import com.curechain.service.BlockchainService;
import com.curechain.service.IpfsService;
import com.curechain.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final UserRepository userRepository;
    private final AccessRequestRepository accessRequestRepository;
    private final IpfsService ipfsService;
    private final BlockchainService blockchainService;
    private final EntityMapper entityMapper;

    @Override
    public String uploadRecord(MultipartFile file, String description) throws Exception {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user not found"));

        // Validate and upload — FileValidator.validate() is called inside this method
        String ipfsHash = ipfsService.uploadFile(file);

        MedicalRecord record = MedicalRecord.builder()
                .patient(patient)
                .fileName(file.getOriginalFilename())
                .description(description)
                .ipfsHash(ipfsHash)
                .build();

        medicalRecordRepository.save(record);
        return ipfsHash;
    }

    @Override
    public String approveAccess(Long requestId) throws Exception {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User patient = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged in user not found"));

        AccessRequest request = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Access request not found"));

        if (!request.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Access denied: This request is not for you.");
        }

        request.setStatus(AccessRequestStatus.APPROVED);
        accessRequestRepository.save(request);

        blockchainService.grantAccess(request.getDoctor().getWalletAddress());
        return request.getDoctor().getName();
    }

    @Override
    public List<MedicalRecordResponseDTO> getPatientRecords() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return medicalRecordRepository.findByPatientEmail(email).stream()
                .map(entityMapper::toMedicalRecordResponseDTO)
                .collect(Collectors.toList());
    }
}
