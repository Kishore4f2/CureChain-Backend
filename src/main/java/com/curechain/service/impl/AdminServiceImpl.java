package com.curechain.service.impl;

import com.curechain.dto.*;
import com.curechain.repository.AccessRequestRepository;
import com.curechain.repository.AuditLogRepository;
import com.curechain.repository.MedicalRecordRepository;
import com.curechain.repository.UserRepository;
import com.curechain.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final AccessRequestRepository accessRequestRepository;
    private final AuditLogRepository auditLogRepository;
    private final EntityMapper entityMapper;

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(entityMapper::toUserResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalRecordResponseDTO> getAllMedicalRecords() {
        return medicalRecordRepository.findAll().stream()
                .map(entityMapper::toMedicalRecordResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccessRequestResponseDTO> getAllAccessRequests() {
        return accessRequestRepository.findAll().stream()
                .map(entityMapper::toAccessRequestResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLogResponseDTO> getAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(entityMapper::toAuditLogResponseDTO)
                .collect(Collectors.toList());
    }
}
