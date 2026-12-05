package com.grantcompliance.portal.controller;

import com.grantcompliance.portal.dto.ExtractionRequest;
import com.grantcompliance.portal.dto.ExtractionResponse;
import com.grantcompliance.portal.service.GrantExtractionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/grant-extractions (200 | 400 | 401 | 503). Never submits (BR-008).
 *
 * <p>behavior_id: FR-010 / BR-008 / AC-005 | source: BRD section 6 FR-010; design contract |
 * confidence: derived.
 */
@RestController
@RequestMapping("/api/v1/grant-extractions")
public class GrantExtractionController {

    private final GrantExtractionService service;

    public GrantExtractionController(GrantExtractionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ExtractionResponse> extract(@Valid @RequestBody ExtractionRequest request) {
        return ResponseEntity.ok(service.extract(request.text()));
    }
}
