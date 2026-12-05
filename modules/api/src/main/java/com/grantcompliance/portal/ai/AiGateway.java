package com.grantcompliance.portal.ai;

import java.util.List;

/**
 * Provider-neutral AI gateway (ADR-002). All methods may throw {@link AiGatewayException}, which
 * is also the contract for timeouts. AI output never decides validation outcome (BR-006).
 *
 * <p>behavior_id: FR-006 / FR-007 / FR-010 / BR-006 | source: BRD section 6; architecture proposal
 * ADR-002 | confidence: derived. Real provider is open (DQ-013).
 */
public interface AiGateway {

    RiskLevel assessRisk(RiskAssessmentInput input);

    String explainRejection(List<FailedRuleInfo> failedRules);

    ExtractedGrantFields extractGrantFields(String text);
}
