package com.grantcompliance.portal.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.GrantComplianceApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.env.StandardEnvironment;

/**
 * NFR-004: the application does not start without configured credentials and has no fallback credential.
 * Case TC-API-069 (DQ-006). Layer IT (context start, no web server).
 */
class StartupCredentialsTest {

    /**
     * Same wiring as GrantComplianceApplication (auto-configuration, component scan, properties scan), minus any
     * test-only configuration classes that other tests declare in this module.
     */
    @AutoConfigurationPackage(basePackages = "com.grantcompliance.portal")
    @EnableAutoConfiguration
    @ConfigurationPropertiesScan("com.grantcompliance.portal")
    @ComponentScan(
            basePackages = "com.grantcompliance.portal",
            excludeFilters = {
                    @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = TestConfiguration.class),
                    // The real entry point would re-scan without this exclusion, so it is not scanned itself.
                    @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = GrantComplianceApplication.class)})
    static class ProductionWiring {
    }

    @AfterEach
    void clearStaticBridge() {
        // A failed start can leave the static bridge pointing at a dead context; same convention as SubmissionFixture.
        ApplicationBeans.setContext(null);
    }

    // TC-API-069 | NFR-004 | BRD NFR-004, DQ-006; application.yml placeholders without default
    @Test
    @DisplayName("TC-API-069 context start without GRANT_AUTH_USERNAME/PASSWORD fails and names GRANT_AUTH_USERNAME")
    void tcApi069ContextDoesNotStartWithoutCredentials() {
        new ApplicationContextRunner()
                // Registered first: drops the real process environment and system properties so nothing leaks in.
                .withInitializer(context -> {
                    var sources = context.getEnvironment().getPropertySources();
                    sources.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
                    sources.remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
                })
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withUserConfiguration(ProductionWiring.class)
                .run(context -> {
                    assertThat(context).hasFailed();
                    Throwable failure = context.getStartupFailure();
                    StringBuilder chain = new StringBuilder();
                    for (Throwable t = failure; t != null; t = t.getCause()) {
                        chain.append(t.getClass().getSimpleName()).append(": ").append(t.getMessage()).append('\n');
                    }
                    assertThat(chain.toString()).contains("GRANT_AUTH_USERNAME");
                });
    }
}
