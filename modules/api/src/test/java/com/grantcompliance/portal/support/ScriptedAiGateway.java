package com.grantcompliance.portal.support;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.AiGatewayException;
import com.grantcompliance.portal.ai.ExtractedGrantFields;
import com.grantcompliance.portal.ai.FailedRuleInfo;
import com.grantcompliance.portal.ai.RiskAssessmentInput;
import com.grantcompliance.portal.ai.RiskLevel;
import java.util.ArrayList;
import java.util.List;

/** Test fake: scripted AI gateway that records calls and can simulate an unavailable provider. */
public final class ScriptedAiGateway implements AiGateway {

    private final RiskLevel risk;
    private final boolean unavailable;
    private final List<RiskAssessmentInput> riskInputs = new ArrayList<>();
    private int explainCalls;
    private int extractCalls;

    private ScriptedAiGateway(RiskLevel risk, boolean unavailable) {
        this.risk = risk;
        this.unavailable = unavailable;
    }

    public static ScriptedAiGateway returning(RiskLevel risk) {
        return new ScriptedAiGateway(risk, false);
    }

    public static ScriptedAiGateway unavailable() {
        return new ScriptedAiGateway(null, true);
    }

    @Override
    public RiskLevel assessRisk(RiskAssessmentInput input) {
        riskInputs.add(input);
        if (unavailable) {
            throw new AiGatewayException("simulated timeout");
        }
        return risk;
    }

    @Override
    public String explainRejection(List<FailedRuleInfo> failedRules) {
        explainCalls++;
        if (unavailable) {
            throw new AiGatewayException("simulated timeout");
        }
        return "scripted explanation";
    }

    @Override
    public ExtractedGrantFields extractGrantFields(String text) {
        extractCalls++;
        if (unavailable) {
            throw new AiGatewayException("simulated timeout");
        }
        return new ExtractedGrantFields(null, null, null);
    }

    public int riskCalls() {
        return riskInputs.size();
    }

    public List<RiskAssessmentInput> riskInputs() {
        return riskInputs;
    }

    public int explainCalls() {
        return explainCalls;
    }

    public int extractCalls() {
        return extractCalls;
    }
}
