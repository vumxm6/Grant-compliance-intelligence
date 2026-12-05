package com.grantcompliance.portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Application entry point.
 *
 * <p>behavior_id: SP-01 (module foundation) | source: artifacts/sprints/S1-plan.md SP-01 |
 * confidence: derived. {@code @ConfigurationPropertiesScan} registers the property classes in
 * {@code config} and {@code guidestar}.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class GrantComplianceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrantComplianceApplication.class, args);
    }
}
