package com.grantcompliance.portal.exception;

import org.springframework.http.HttpStatus;

/**
 * Business/boundary failure carrying the HTTP status and a stable error code.
 *
 * <p>behavior_id: error envelope | source: design contract ASSUMPTION-API-08 (DQ-API-05) |
 * confidence: assumption. Messages must never contain submission payload or credentials.
 */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final HttpStatus status;
    private final String code;

    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    public static ApiException conflict(String code, String message) {
        return new ApiException(HttpStatus.CONFLICT, code, message);
    }

    /** AI collaborator unavailable or timed out (ASSUMPTION-API-02, DQ-API-02). */
    public static ApiException aiUnavailable() {
        return new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", "AI service unavailable");
    }
}
