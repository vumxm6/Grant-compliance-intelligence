package com.grantcompliance.portal.support;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.config.ApplicationBeans;
import com.grantcompliance.portal.controller.GrantSubmissionController;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import com.grantcompliance.portal.security.CurrentDonor;
import com.grantcompliance.portal.service.GrantSubmissionService;
import com.grantcompliance.portal.service.RiskAssessmentService;
import com.grantcompliance.portal.service.SubmissionOrchestrator;
import com.grantcompliance.portal.validation.ValidationEngine;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.ApplicationContext;

/**
 * Plain-object wiring of the real orchestrator, service and controller with an in-memory repository,
 * fixed clock and sequential ids. Installs the ApplicationBeans bridge and CurrentDonor; close() undoes both.
 */
public final class SubmissionFixture implements AutoCloseable {

    public final Map<String, GrantSubmissionEntity> store = new LinkedHashMap<>();
    public final GrantSubmissionRepository repository = mock(GrantSubmissionRepository.class);
    public final GrantSubmissionQueryRepository queryRepository = mock(GrantSubmissionQueryRepository.class);
    public final SequenceIdGenerator ids = new SequenceIdGenerator("id-");
    public final SubmissionOrchestrator orchestrator;
    public final GrantSubmissionService service;
    public final GrantSubmissionController controller;

    public SubmissionFixture(AiGateway gateway, BigDecimal priorApprovedTotal) {
        when(repository.save(any(GrantSubmissionEntity.class))).thenAnswer(invocation -> {
            GrantSubmissionEntity entity = invocation.getArgument(0);
            store.put(entity.getId(), entity);
            return entity;
        });
        when(repository.findAll()).thenAnswer(invocation -> new ArrayList<>(store.values()));
        when(repository.findById(anyString())).thenAnswer(
                invocation -> Optional.ofNullable(store.get(invocation.<String>getArgument(0))));
        when(queryRepository.sumAmountByDonorAndOutcomeBetween(any(), any(), any(), any()))
                .thenReturn(priorApprovedTotal);

        Clock clock = Clock.fixed(Fixtures.TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        var properties = Fixtures.rulesProperties();
        ValidationEngine engine = new ValidationEngine(Fixtures.rules(queryRepository, properties));
        RiskAssessmentService risk = new RiskAssessmentService(gateway, properties);
        this.orchestrator = new SubmissionOrchestrator(engine, risk, repository, ids, clock);
        this.service = new GrantSubmissionService(repository);
        this.controller = new GrantSubmissionController(service);

        ApplicationContext context = mock(ApplicationContext.class);
        when(context.getBean(SubmissionOrchestrator.class)).thenReturn(orchestrator);
        ApplicationBeans.setContext(context);
        CurrentDonor.set(Fixtures.DONOR);
    }

    @Override
    public void close() {
        CurrentDonor.clear();
        ApplicationBeans.setContext(null);
    }
}
