package com.grantcompliance.portal.service;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.FailedRuleInfo;
import com.grantcompliance.portal.dto.ExplanationResponse;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import com.grantcompliance.portal.validation.Outcome;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Plain-language explanation of a rejection. Not persisted (ASSUMPTION-API-04).
 *
 * <p>behavior_id: FR-007 / AC-004 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md
 * section 6 FR-007; design contract ASSUMPTION-API-02/04 (DQ-009, DQ-API-02 open) | confidence:
 * derived.
 */
@Service
public class RejectionExplanationService {

    private static final Logger LOG = LoggerFactory.getLogger(RejectionExplanationService.class);

    private final GrantSubmissionRepository repository;
    private final AiGateway gateway;

    public RejectionExplanationService(GrantSubmissionRepository repository, AiGateway gateway) {
        this.repository = repository;
        this.gateway = gateway;
    }

    @Transactional(readOnly = true)
    public ExplanationResponse explain(String submissionId) {
        GrantSubmissionEntity entity = repository.findById(submissionId)
                .orElseThrow(() -> ApiException.notFound("Submission not found"));
        if (!Outcome.REJECTED.label().equals(entity.getOutcome())) {
            throw ApiException.conflict("NOT_REJECTED", "Only rejected submissions can be explained");
        }
        List<FailedRuleInfo> failed = FailedRuleCodec.decode(entity.getFailedRules(), entity.getFailedRuleDetails());
        try {
            String explanation = gateway.explainRejection(failed);
            return new ExplanationResponse(entity.getId(), explanation);
        } catch (RuntimeException ex) {
            LOG.warn("AI explanation unavailable: {}", ex.getClass().getSimpleName());
            throw ApiException.aiUnavailable();
        }
    }
}
