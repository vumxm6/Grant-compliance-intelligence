package com.grantcompliance.portal.support;

import com.grantcompliance.portal.ai.StubAiGateway;
import com.grantcompliance.portal.dto.GrantSubmissionResponse;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * Scenario helpers for the registry classes (GrantSubmissionControllerTest, GrantSubmissionServiceTest).
 * Real controller, service, orchestrator, rules and StubAiGateway; in-memory repository; fixed clock and ids.
 * Deviation noted in the results file: these cases are designed at layer IT but run here as plain calls.
 */
public final class RegistryScenarios {

    private RegistryScenarios() {
    }

    public static ResponseEntity<GrantSubmissionResponse> post(String amount, String organization, String purpose) {
        try (SubmissionFixture fx = new SubmissionFixture(new StubAiGateway(), null)) {
            return fx.controller.create(Fixtures.request(amount, organization, purpose));
        }
    }

    public static List<GrantSubmissionResponse> postTwoThenList() {
        try (SubmissionFixture fx = new SubmissionFixture(new StubAiGateway(), null)) {
            fx.controller.create(Fixtures.request("15000", Fixtures.RED_CROSS, Fixtures.RELIEF));
            fx.controller.create(Fixtures.request("30000", Fixtures.RED_CROSS, Fixtures.RELIEF));
            return fx.controller.list().getBody();
        }
    }

    /** Creates through GrantSubmissionService and returns the row that reached the repository. */
    public static GrantSubmissionEntity createAndLoadRow(String amount) {
        try (SubmissionFixture fx = new SubmissionFixture(new StubAiGateway(), null)) {
            GrantSubmissionResponse response =
                    fx.service.create(Fixtures.request(amount, Fixtures.RED_CROSS, Fixtures.RELIEF));
            return fx.store.get(response.getId());
        }
    }
}
