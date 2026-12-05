package com.grantcompliance.portal.service;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.ExtractedGrantFields;
import com.grantcompliance.portal.dto.ExtractionResponse;
import com.grantcompliance.portal.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Natural-language field extraction. Gateway only: no repository access and never submits (BR-008).
 *
 * <p>behavior_id: FR-010 / BR-008 / AC-005 | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6; design contract
 * ASSUMPTION-API-02 (DQ-010, DQ-API-02 open) | confidence: explicit (no submit), derived (rest).
 */
@Service
public class GrantExtractionService {

    private static final Logger LOG = LoggerFactory.getLogger(GrantExtractionService.class);

    private final AiGateway gateway;

    public GrantExtractionService(AiGateway gateway) {
        this.gateway = gateway;
    }

    public ExtractionResponse extract(String text) {
        try {
            ExtractedGrantFields fields = gateway.extractGrantFields(text);
            if (fields == null) {
                return new ExtractionResponse(null, null, null);
            }
            return new ExtractionResponse(fields.amount(), fields.organization(), fields.purpose());
        } catch (RuntimeException ex) {
            LOG.warn("AI extraction unavailable: {}", ex.getClass().getSimpleName());
            throw ApiException.aiUnavailable();
        }
    }
}
