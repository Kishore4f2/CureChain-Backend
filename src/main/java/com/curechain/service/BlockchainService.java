package com.curechain.service;

import java.util.List;

public interface BlockchainService {
    void addRecord(String hash) throws Exception;

    void grantAccess(String doctorAddress) throws Exception;

    List<String> getRecords(String patientAddress) throws Exception;
}
