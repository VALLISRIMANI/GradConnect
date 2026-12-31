package com.gradconnect.exception;

import org.springframework.http.HttpStatus;

/** For errors that need a specific HTTP status (422, 429, 502, 503...). */
public class ApiException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}