package com.grantcompliance.portal.service;

import com.grantcompliance.portal.ai.RiskLevel;
import com.grantcompliance.portal.config.IdGenerator;
import com.grantcompliance.portal.dto.GrantSubmissionRequest;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import com.grantcompliance.portal.security.CurrentDonor;
import com.grantcompliance.portal.validation.RuleResult;
import com.grantcompliance.portal.validation.ValidationContext;
import com.grantcompliance.portal.validation.ValidationEngine;
import com.grantcompliance.portal.validation.ValidationOutcome;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Single submission path: validate first, then risk, then persist one immutable row.
 *
 * <p>behavior_id: BR-007 / FR-004 / FR-008 / BR-009 / FR-012 | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6; design contract
 * ASSUMPTION-API-03, ASSUMPTION-API-09, ASSUMPTION-API-11 | confidence: explicit (single path),
 * derived (persistence shape). Rows are append-only: no update or delete is ever called.
 */
@Service
public class SubmissionOrchestrator {

    private final ValidationEngine engine;
    private final RiskAssessmentService riskService;
    private final GrantSubmissionRepository repository;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public SubmissionOrchestrator(
            ValidationEngine engine,
            RiskAssessmentService riskService,
            GrantSubmissionRepository repository,
            IdGenerator idGenerator,
            Clock clock) {
        this.engine = engine;
        this.riskService = riskService;
        this.repository = repository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public GrantSubmissionEntity submit(GrantSubmissionRequest request) {
        if (request.getAmount() == null) {
            throw ApiException.badRequest("amount is required");
        }
        String donor = CurrentDonor.require();
        LocalDate today = LocalDate.now(clock);
        ValidationContext context = new ValidationContext(
                request.getAmount(), request.getOrganization(), request.getPurpose(), donor, today);

        ValidationOutcome outcome = engine.validate(context);
        List<RuleResult> failed = outcome.failedRules();
        Optional<RiskLevel> risk = riskService.assess(outcome.outcome(), context, failed);

        GrantSubmissionEntity entity = new GrantSubmissionEntity();
        entity.setId(idGenerator.next());
        entity.setAmount(request.getAmount());
        entity.setOrganization(request.getOrganization());
        entity.setPurpose(request.getPurpose());
        entity.setDonorUsername(donor);
        entity.setSubmittedOn(today);
        entity.setOutcome(outcome.outcome().label());
        entity.setRiskLevel(risk.map(RiskLevel::label).orElse(null));
        entity.setRulesApplied(String.join(",", outcome.appliedRuleIds()));
        entity.setFailedRules(FailedRuleCodec.encodeIds(failed));
        entity.setFailedRuleDetails(FailedRuleCodec.encodeDetails(failed));
        return repository.save(entity);
    }
}
