package com.grantcompliance.portal.config;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Static bridge to the Spring context. Needed because the template-owned service constructor
 * accepts only the repository; the agent-owned region obtains the orchestrator through here.
 *
 * <p>behavior_id: BR-007 (single validation path) | source: artifacts/sprints/S1-plan.md SP-01;
 * java_master_templates/service_java.j2 constraint | confidence: derived.
 */
@Component
public class ApplicationBeans implements ApplicationContextAware {

    private static volatile ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /** Replaces the context; intended for tests. */
    public static void setContext(ApplicationContext applicationContext) {
        context = applicationContext;
    }

    public static <T> T get(Class<T> type) {
        ApplicationContext current = context;
        if (current == null) {
            throw new IllegalStateException("Application context not initialised");
        }
        return current.getBean(type);
    }
}
