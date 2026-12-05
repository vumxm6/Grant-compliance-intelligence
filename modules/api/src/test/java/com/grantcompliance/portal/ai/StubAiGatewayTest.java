package com.grantcompliance.portal.ai;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** StubAiGateway supporting tests (FR-006 risk, FR-007 explanation, FR-010 extraction; ASSUMPTION-API-05). */
class StubAiGatewayTest {

    private final StubAiGateway gateway = new StubAiGateway();

    @Test
    @DisplayName("FR-006 supporting: risk is High iff any rule failed")
    void riskHighOnlyWhenRulesFailed() {
        RiskAssessmentInput failed = new RiskAssessmentInput(new BigDecimal("30000"), "Red Cross", "relief", List.of("BR-001"));
        RiskAssessmentInput clean = new RiskAssessmentInput(new BigDecimal("100"), "Red Cross", "relief", List.of());
        RiskAssessmentInput nullIds = new RiskAssessmentInput(new BigDecimal("100"), "Red Cross", "relief", null);

        assertThat(gateway.assessRisk(failed)).isEqualTo(RiskLevel.HIGH);
        assertThat(gateway.assessRisk(clean)).isEqualTo(RiskLevel.LOW);
        assertThat(gateway.assessRisk(nullIds)).isEqualTo(RiskLevel.LOW);
    }

    @Test
    @DisplayName("FR-007 supporting: explanation names every failed rule id")
    void explanationNamesEveryFailedRule() {
        String text = gateway.explainRejection(List.of(
                new FailedRuleInfo("BR-001", "amount detail"), new FailedRuleInfo("BR-002", "organization detail")));

        assertThat(text).startsWith("This grant was rejected because it failed: ")
                .contains("BR-001 (amount detail)").contains("BR-002 (organization detail)");
    }

    @Test
    @DisplayName("FR-010 supporting: example sentence yields 15000 / Red Cross / disaster relief")
    void extractsExampleSentence() {
        ExtractedGrantFields fields =
                gateway.extractGrantFields("I want to donate $15,000 to Red Cross for disaster relief.");

        assertThat(fields.amount()).isEqualByComparingTo(new BigDecimal("15000"));
        assertThat(fields.organization()).isEqualTo("Red Cross");
        assertThat(fields.purpose()).isEqualTo("disaster relief");
    }

    @Test
    @DisplayName("FR-010 supporting: missing parts come back null, null text does not throw")
    void missingPartsAreNull() {
        ExtractedGrantFields noAmount = gateway.extractGrantFields("I want to donate to Red Cross for disaster relief.");
        ExtractedGrantFields noParts = gateway.extractGrantFields("hello there");
        ExtractedGrantFields nullText = gateway.extractGrantFields(null);

        assertThat(noAmount.amount()).isNull();
        assertThat(noAmount.organization()).isEqualTo("Red Cross");
        assertThat(noParts.amount()).isNull();
        assertThat(noParts.organization()).isNull();
        assertThat(noParts.purpose()).isNull();
        assertThat(nullText).isEqualTo(new ExtractedGrantFields(null, null, null));
    }

    @Test
    @DisplayName("FR-010 supporting: decimal amount without thousands separator is parsed")
    void parsesDecimalAmount() {
        ExtractedGrantFields fields = gateway.extractGrantFields("Give $250.50 to Red Cross for food drive");

        assertThat(fields.amount()).isEqualByComparingTo(new BigDecimal("250.50"));
        assertThat(fields.organization()).isEqualTo("Red Cross");
        assertThat(fields.purpose()).isEqualTo("food drive");
    }
}
