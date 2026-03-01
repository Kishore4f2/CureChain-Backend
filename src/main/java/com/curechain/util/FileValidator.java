package com.curechain.util;

import com.curechain.exception.FileValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Utility class for validating uploaded files before sending to IPFS.
 *
 * Rules enforced:
 * - File must not be empty
 * - File size must not exceed the configured maximum
 * - File MIME type must be in the allowed list
 */
public class FileValidator {

    /** Maximum file size: 50 MB */
    public static final long MAX_FILE_SIZE_BYTES = 50 * 1024 * 1024L;

    /** Allowed MIME content types for medical records */
    public static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "application/dicom", // DICOM medical imaging
            "application/octet-stream", // Generic binary (DICOM sometimes advertised as this)
            "text/plain",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
            "application/msword" // .doc
    );

    private FileValidator() {
        // Utility class — not instantiable
    }

    /**
     * Validate a multipart file against all upload rules.
     * Throws {@link FileValidationException} if any rule is violated.
     */
    public static void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileValidationException("File must not be empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new FileValidationException(
                    String.format("File size %.2f MB exceeds the maximum allowed size of 50 MB.",
                            file.getSize() / (1024.0 * 1024.0)));
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new FileValidationException(
                    "Unsupported file type: '" + contentType + "'. " +
                            "Allowed types: PDF, JPEG, PNG, GIF, WebP, DICOM, TXT, DOC, DOCX.");
        }

        // Check original filename for basic path traversal protection
        String filename = file.getOriginalFilename();
        if (filename != null && (filename.contains("..") || filename.contains("/") || filename.contains("\\"))) {
            throw new FileValidationException("Invalid file name: '" + filename + "'.");
        }
    }
}
