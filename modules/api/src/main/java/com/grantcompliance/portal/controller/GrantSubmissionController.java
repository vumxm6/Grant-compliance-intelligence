package com.grantcompliance.portal.controller;

import com.grantcompliance.portal.dto.GrantSubmissionRequest;
import com.grantcompliance.portal.dto.GrantSubmissionResponse;
import com.grantcompliance.portal.service.GrantSubmissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/grant-submissions")
public class GrantSubmissionController {

    private final GrantSubmissionService service;

    public GrantSubmissionController(GrantSubmissionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<GrantSubmissionResponse>> list() {
        return ResponseEntity.ok(service.list());
    }

    @PostMapping
    public ResponseEntity<GrantSubmissionResponse> create(@Valid @RequestBody GrantSubmissionRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }
}
