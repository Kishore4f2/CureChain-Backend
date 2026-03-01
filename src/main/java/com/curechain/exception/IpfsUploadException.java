package com.curechain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when IPFS upload or communication fails.
 */
@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class IpfsUploadException extends RuntimeException {
    public IpfsUploadException(String message, Throwable cause) {
        super(message, cause);
    }

    public IpfsUploadException(String message) {
        super(message);
    }
}
