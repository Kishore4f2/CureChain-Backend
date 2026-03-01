package com.curechain.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IpfsService {
    /**
     * Upload raw file bytes to IPFS.
     * @param fileData raw bytes of the file
     * @return the IPFS CID (Content Identifier) of the pinned file
     */
    String uploadFile(byte[] fileData) throws IOException;

    /**
     * Upload a MultipartFile to IPFS with built-in validation.
     * Validates file size and content type before uploading.
     * @param file the multipart file from the HTTP request
     * @return the IPFS CID (Content Identifier) of the pinned file
     */
    String uploadFile(MultipartFile file) throws IOException;
}
