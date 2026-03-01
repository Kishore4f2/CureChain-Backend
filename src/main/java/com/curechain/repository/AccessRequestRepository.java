package com.curechain.repository;

import com.curechain.entity.AccessRequest;
import com.curechain.entity.AccessRequestStatus;
import com.curechain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    List<AccessRequest> findByPatient(User patient);

    List<AccessRequest> findByDoctor(User doctor);

    List<AccessRequest> findByPatientAndStatus(User patient, AccessRequestStatus status);

    List<AccessRequest> findByDoctorAndStatus(User doctor, AccessRequestStatus status);
}
