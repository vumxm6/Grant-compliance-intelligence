package com.grantcompliance.portal.ai;

/**
 * Unchecked failure of the AI collaborator, including timeouts.
 *
 * <p>behavior_id: FR-006 / FR-007 / FR-010 | source: design contract ASSUMPTION-API-02 (DQ-API-02) |
 * confidence: assumption.
 */
public class AiGatewayException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AiGatewayException(String message) {
        super(message);
    }

    public AiGatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
