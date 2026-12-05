package com.grantcompliance.portal.controller;

import com.grantcompliance.portal.dto.LoginRequest;
import com.grantcompliance.portal.dto.LoginResponse;
import com.grantcompliance.portal.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/auth/login (200 | 400 | 401).
 *
 * <p>behavior_id: FR-001 / AC-011 | source: BRD section 6 FR-001; design contract ASSUMPTION-API-07 |
 * confidence: derived.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(new LoginResponse(service.login(request.username(), request.password())));
    }
}
