package com.grantcompliance.portal.controller;

import com.grantcompliance.portal.dto.ExplanationResponse;
import com.grantcompliance.portal.service.RejectionExplanationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/grant-submissions/{submissionId}/explanation (200 | 401 | 404 | 409 | 503).
 *
 * <p>behavior_id: FR-007 / AC-004 | source: BRD section 6 FR-007; design contract | confidence: derived.
 */
@RestController
@RequestMapping("/api/v1/grant-submissions")
public class RejectionExplanationController {

    private final RejectionExplanationService service;

    public RejectionExplanationController(RejectionExplanationService service) {
        this.service = service;
    }

    @PostMapping("/{submissionId}/explanation")
    public ResponseEntity<ExplanationResponse> explain(@PathVariable String submissionId) {
        return ResponseEntity.ok(service.explain(submissionId));
    }
}
