package com.curechain.service.impl;

import com.curechain.exception.IpfsUploadException;
import com.curechain.service.IpfsService;
import com.curechain.util.FileValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * IPFS service backed by Pinata Cloud.
 *
 * Files are uploaded via the Pinata REST API:
 * POST https://api.pinata.cloud/pinning/pinFileToIPFS
 *
 * Authentication uses API key + secret in request headers.
 * The returned {@code IpfsHash} is the IPFS CID of the pinned file.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IpfsServiceImpl implements IpfsService {

    private static final String PINATA_PIN_URL = "https://api.pinata.cloud/pinning/pinFileToIPFS";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${pinata.api-key}")
    private String pinataApiKey;

    @Value("${pinata.secret-api-key}")
    private String pinataSecretApiKey;

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Upload raw bytes to Pinata IPFS.
     * Uses a generic filename "upload.bin" since no filename is provided.
     */
    @Override
    public String uploadFile(byte[] fileData) throws IOException {
        if (fileData == null || fileData.length == 0) {
            throw new IpfsUploadException("Cannot upload empty file data to IPFS.");
        }
        log.debug("Uploading {} raw bytes to Pinata IPFS", fileData.length);
        return pinToPinata(fileData, "upload.bin", "application/octet-stream");
    }

    /**
     * Validate and upload a MultipartFile to Pinata IPFS.
     * Validates file size and allowed content types before uploading.
     */
    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        // Validate file (throws FileValidationException on failure)
        FileValidator.validate(file);

        String filename = file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "upload";
        String contentType = file.getContentType() != null
                ? file.getContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        log.info("Uploading to Pinata IPFS — file: '{}', size: {} bytes, type: {}",
                filename, file.getSize(), contentType);

        return pinToPinata(file.getBytes(), filename, contentType);
    }

    // ── Internal Pinata upload ────────────────────────────────────────────────

    /**
     * Sends a multipart POST request to Pinata and returns the IPFS CID.
     *
     * @param data        raw file bytes
     * @param filename    original filename (preserved as Pinata pin name)
     * @param contentType MIME type of the file
     * @return IPFS CID (value of the {@code IpfsHash} field in the Pinata response)
     */
    private String pinToPinata(byte[] data, String filename, String contentType) {
        try {
            // ── Build request headers ─────────────────────────────────────────
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("pinata_api_key", pinataApiKey);
            headers.set("pinata_secret_api_key", pinataSecretApiKey);

            // ── Build multipart body ──────────────────────────────────────────
            // ByteArrayResource with getFilename() overridden so Pinata
            // picks up the correct file name in the Content-Disposition part.
            ByteArrayResource fileResource = new ByteArrayResource(data) {
                @Override
                public String getFilename() {
                    return filename;
                }
            };

            HttpHeaders filePart = new HttpHeaders();
            filePart.setContentType(MediaType.parseMediaType(contentType));

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new HttpEntity<>(fileResource, filePart));

            // ── Execute POST ──────────────────────────────────────────────────
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(PINATA_PIN_URL, request, String.class);

            // ── Parse IpfsHash from JSON response ─────────────────────────────
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());
                String cid = json.path("IpfsHash").asText(null);

                if (cid == null || cid.isBlank()) {
                    throw new IpfsUploadException(
                            "Pinata succeeded but IpfsHash is missing in response: "
                                    + response.getBody());
                }

                log.info("Pinata upload success — file: '{}', CID: {}", filename, cid);
                return cid;
            }

            throw new IpfsUploadException(
                    "Pinata returned unexpected status " + response.getStatusCode()
                            + ": " + response.getBody());

        } catch (IpfsUploadException e) {
            throw e; // re-throw our typed exceptions as-is

        } catch (HttpClientErrorException e) {
            log.error("Pinata 4xx error for '{}' — status: {}, body: {}",
                    filename, e.getStatusCode(), e.getResponseBodyAsString());
            throw new IpfsUploadException(
                    "Pinata rejected the upload (HTTP " + e.getStatusCode() + "): "
                            + e.getResponseBodyAsString(),
                    e);

        } catch (HttpServerErrorException e) {
            log.error("Pinata 5xx error for '{}' — status: {}, body: {}",
                    filename, e.getStatusCode(), e.getResponseBodyAsString());
            throw new IpfsUploadException(
                    "Pinata service error (HTTP " + e.getStatusCode() + "). Please retry later.", e);

        } catch (IOException e) {
            log.error("Failed to read/parse Pinata response for '{}': {}", filename, e.getMessage(), e);
            throw new IpfsUploadException(
                    "Failed to parse Pinata response for '" + filename + "': " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("Unexpected error uploading '{}' to Pinata: {}", filename, e.getMessage(), e);
            throw new IpfsUploadException(
                    "Unexpected error while uploading '" + filename + "' to Pinata IPFS.", e);
        }
    }
}
