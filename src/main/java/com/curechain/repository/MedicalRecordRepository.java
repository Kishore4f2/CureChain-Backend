package com.curechain.repository;

import com.curechain.entity.MedicalRecord;
import com.curechain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatient(User patient);

    List<MedicalRecord> findByPatientId(Long patientId);

    List<MedicalRecord> findByPatientEmail(String email);
}
