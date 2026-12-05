-- V1__create_grant_submission.sql
-- Forward-only, additive (CREATE only; no DROP). ANSI-portable types.
-- Lineage: S1-plan SP-01; design contract PERSISTENCE section.
--
-- Behavior ids:
--   FR-008 / BR-009  persist every submission with its outcome (immutable row = audit trail)
--   FR-004           outcome (Approved / Rejected) stored in outcome
--   FR-005           failed rule ids and details stored in failed_rules / failed_rule_details
--   FR-006           risk level (Low / High) stored in risk_level; nullable when AI is unavailable
--   BR-004           index (donor_username, submitted_on) supports the annual donor limit sum
--
-- Assumptions / open questions:
--   ASSUMPTION-API-01  H2 + Flyway for local/test; DB product open (DQ-API-01)
--   ASSUMPTION-API-03  audit trail = this immutable row; no per-rule table (DQ-007 open)
--   ASSUMPTION-API-04  rejection explanation is NOT persisted (DQ-009 open)
--   DQ-API-01          production DB product undecided
--   DQ-API-04          column length limits are placeholders; amount sign/zero unspecified
--
-- Column names equal Hibernate default snake_case of GrantSubmissionEntity fields
-- (ddl-auto=validate): donorUsername -> donor_username, submittedOn -> submitted_on,
-- riskLevel -> risk_level, rulesApplied -> rules_applied, failedRules -> failed_rules,
-- failedRuleDetails -> failed_rule_details.
-- Rollback: forward-only; any reversal is a new later migration (none needed).

CREATE TABLE grant_submission (
  id VARCHAR(36) NOT NULL,
  amount DECIMAL(19,2) NOT NULL,
  organization VARCHAR(255) NOT NULL,
  purpose VARCHAR(4000) NOT NULL,
  donor_username VARCHAR(255) NOT NULL,
  submitted_on DATE NOT NULL,
  outcome VARCHAR(16) NOT NULL,
  risk_level VARCHAR(16),
  rules_applied VARCHAR(255) NOT NULL,
  failed_rules VARCHAR(255) NOT NULL,
  failed_rule_details VARCHAR(4000) NOT NULL,
  CONSTRAINT pk_grant_submission PRIMARY KEY (id)
);

CREATE INDEX idx_grant_submission_donor_date ON grant_submission (donor_username, submitted_on);
