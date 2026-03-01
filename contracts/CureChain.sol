// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

/**
 * @title CureChain
 * @dev Secure decentralized storage and access control for medical records.
 */
contract CureChain {

    struct Record {
        string ipfsHash;
        uint256 timestamp;
    }

    // Mapping: Patient Address => List of their medical records
    mapping(address => Record[]) private patientRecords;

    // Mapping: Patient Address => Doctor Address => Access Status
    mapping(address => mapping(address => bool)) private accessPermissions;

    event RecordAdded(address indexed patient, string ipfsHash);
    event AccessGranted(address indexed patient, address indexed doctor);
    event AccessRevoked(address indexed patient, address indexed doctor);

    /**
     * @dev Allows a patient to add a new medical record hash.
     * @param _ipfsHash The IPFS CID of the medical record.
     */
    function addRecord(string memory _ipfsHash) public {
        require(bytes(_ipfsHash).length > 0, "IPFS hash cannot be empty");
        
        patientRecords[msg.sender].push(Record({
            ipfsHash: _ipfsHash,
            timestamp: block.timestamp
        }));

        emit RecordAdded(msg.sender, _ipfsHash);
    }

    /**
     * @dev Grants access to a specific doctor.
     * @param _doctor The address of the doctor being granted access.
     */
    function grantAccess(address _doctor) public {
        require(_doctor != address(0), "Invalid doctor address");
        require(_doctor != msg.sender, "Cannot grant access to yourself");
        
        accessPermissions[msg.sender][_doctor] = true;
        emit AccessGranted(msg.sender, _doctor);
    }

    /**
     * @dev Revokes access from a specific doctor.
     * @param _doctor The address of the doctor being revoked access.
     */
    function revokeAccess(address _doctor) public {
        accessPermissions[msg.sender][_doctor] = false;
        emit AccessRevoked(msg.sender, _doctor);
    }

    /**
     * @dev Checks if a doctor has access to a patient's records.
     * @param _patient The address of the patient.
     * @param _doctor The address of the doctor.
     */
    function checkAccess(address _patient, address _doctor) public view returns (bool) {
        return _patient == _doctor || accessPermissions[_patient][_doctor];
    }

    /**
     * @dev Retrieves all records for a patient. 
     * Accessible by the patient themselves or an authorized doctor.
     * @param _patient The address of the patient whose records are being requested.
     */
    function getRecords(address _patient) public view returns (Record[] memory) {
        require(
            msg.sender == _patient || accessPermissions[_patient][msg.sender],
            "Access denied: Not authorized"
        );
        
        return patientRecords[_patient];
    }
}
