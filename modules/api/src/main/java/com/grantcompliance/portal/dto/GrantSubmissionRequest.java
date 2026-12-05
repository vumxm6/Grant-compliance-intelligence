package com.grantcompliance.portal.dto;

import jakarta.validation.constraints.NotBlank;

public class GrantSubmissionRequest {


    private java.math.BigDecimal amount;

    public java.math.BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(java.math.BigDecimal amount) {
        this.amount = amount;
    }


    @NotBlank

    private String organization;

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }


    @NotBlank

    private String purpose;

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }


    private String donorUsername;

    public String getDonorUsername() {
        return donorUsername;
    }

    public void setDonorUsername(String donorUsername) {
        this.donorUsername = donorUsername;
    }


    private java.time.LocalDate submittedOn;

    public java.time.LocalDate getSubmittedOn() {
        return submittedOn;
    }

    public void setSubmittedOn(java.time.LocalDate submittedOn) {
        this.submittedOn = submittedOn;
    }


    private String outcome;

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }


    private String riskLevel;

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }


    private String rulesApplied;

    public String getRulesApplied() {
        return rulesApplied;
    }

    public void setRulesApplied(String rulesApplied) {
        this.rulesApplied = rulesApplied;
    }


    private String failedRules;

    public String getFailedRules() {
        return failedRules;
    }

    public void setFailedRules(String failedRules) {
        this.failedRules = failedRules;
    }


    private String failedRuleDetails;

    public String getFailedRuleDetails() {
        return failedRuleDetails;
    }

    public void setFailedRuleDetails(String failedRuleDetails) {
        this.failedRuleDetails = failedRuleDetails;
    }

}
