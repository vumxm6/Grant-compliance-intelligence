package com.grantcompliance.portal.service;

import com.grantcompliance.portal.dto.GrantSubmissionRequest;
import com.grantcompliance.portal.dto.GrantSubmissionResponse;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrantSubmissionService {

    private final GrantSubmissionRepository repository;

    public GrantSubmissionService(GrantSubmissionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<GrantSubmissionResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public GrantSubmissionResponse create(GrantSubmissionRequest request) {
        // === AGENT-OWNED DOMAIN (cited only) ===
        // behavior_id: BR-007 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6 BR-007 | confidence: explicit
        // One validation path for every submission (form or NL-extracted values).
        GrantSubmissionEntity saved = com.grantcompliance.portal.config.ApplicationBeans
                .get(com.grantcompliance.portal.service.SubmissionOrchestrator.class)
                .submit(request);
        return toResponse(saved);
        // === END AGENT-OWNED DOMAIN ===
    }

    private GrantSubmissionResponse toResponse(GrantSubmissionEntity entity) {
        GrantSubmissionResponse response = new GrantSubmissionResponse();

        response.setId(entity.getId());

        response.setAmount(entity.getAmount());

        response.setOrganization(entity.getOrganization());

        response.setPurpose(entity.getPurpose());

        response.setDonorUsername(entity.getDonorUsername());

        response.setSubmittedOn(entity.getSubmittedOn());

        response.setOutcome(entity.getOutcome());

        response.setRiskLevel(entity.getRiskLevel());

        response.setRulesApplied(entity.getRulesApplied());

        response.setFailedRules(entity.getFailedRules());

        response.setFailedRuleDetails(entity.getFailedRuleDetails());

        return response;
    }
}
