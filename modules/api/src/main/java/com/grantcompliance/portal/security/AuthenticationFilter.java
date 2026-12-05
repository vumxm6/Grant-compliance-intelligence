package com.grantcompliance.portal.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Requires a valid bearer token on every {@code /api/v1/} URI except the login endpoint.
 *
 * <p>behavior_id: FR-001 / AC-011 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md
 * section 6 FR-001; design contract ASSUMPTION-API-07, ASSUMPTION-API-08 | confidence: derived.
 */
@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private static final String API_PREFIX = "/api/v1/";
    private static final String LOGIN_URI = "/api/v1/auth/login";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String UNAUTHORIZED_BODY =
            "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication required\"}";

    private final TokenStore tokenStore;

    public AuthenticationFilter(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !uri.startsWith(API_PREFIX) || uri.equals(LOGIN_URI);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        Optional<String> donor = Optional.empty();
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            donor = tokenStore.resolve(header.substring(BEARER_PREFIX.length()).trim());
        }
        if (donor.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(UNAUTHORIZED_BODY);
            return;
        }
        CurrentDonor.set(donor.get());
        try {
            filterChain.doFilter(request, response);
        } finally {
            CurrentDonor.clear();
        }
    }
}
