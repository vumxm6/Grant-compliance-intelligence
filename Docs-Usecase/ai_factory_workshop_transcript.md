# AI Factory Workshop Meeting Transcript

**Project:** AI-Powered Donor Grant Compliance Portal
**Purpose:** End-to-end AI Factory workshop scenario covering product ownership, architecture, development, testing, AI risk assessment, explainable AI, and natural language grant submission.
**Format:** Speaker-labeled meeting transcript, organized by meeting. Speaker roles are used in place of personal names.

---

## Participants

| Role | Responsibility in the workshop |
|---|---|
| Business Sponsor | Owns the business problem and the outcome of the portal |
| AI Product Owner | Defines scope, features, and product decisions |
| Donor Operations Manager | Describes the grant intake process and data captured |
| Compliance Officer | Describes compliance review and rejection handling |

---

## Meeting 1: Business Problem Discovery

**Business Sponsor:** We process donor grant requests, and we spend a significant amount of effort on manual compliance reviews.

**AI Product Owner:** What information is captured on each grant request?

**Donor Operations Manager:** Grant amount, grantee organization, and purpose.

**Compliance Officer:** We also manually explain rejections. Every time a grant is declined, someone has to write out the reason for the requester.

**AI Product Owner:** Then we will build an AI-powered donor portal with three core capabilities: compliance validation, risk assessment, and explainable decisions. The goal is to reduce manual review effort and make every rejection explainable without manual write-ups.

---

## Meeting 2: Requirements Workshop

**AI Product Owner:** Let us confirm the feature list. The portal includes the following features:

1. Login
2. Grant Submission
3. Rule Validation
4. AI Risk Assessment
5. Explain Rejection
6. Audit Trail

**Compliance Officer:** The compliance rules are fixed and must be enforced exactly as written:

- The grant amount must be less than or equal to $25,000.
- Only approved organizations may receive grants.
- Grants may not fund political activities.
- Annual donor limit checks must be applied.

**AI Product Owner:** The annual donor limit value was not confirmed in this meeting. It will be captured as a configurable rule before development starts.

**Donor Operations Manager:** Every submission must be recorded in the audit trail, including the outcome and the rules that were applied.

---

## Meeting 3: Architecture Discussion

**AI Product Owner:** The target architecture is a layered flow:

**Next.js Frontend → Spring Boot Backend → Validation Engine → AI Services → Database**

**Architect:** One design principle matters most here. AI handles intelligence and explanations. Deterministic rules remain in the validation engine. The AI never decides whether a grant is compliant on its own.

**Compliance Officer:** That is the right split. Compliance outcomes must be reproducible and auditable, so they cannot depend on a model's judgment.

**AI Product Owner:** Agreed. AI Services will perform risk scoring, natural language extraction, and explanation generation. The Validation Engine will return pass or fail results for each rule, and the database will store both.

---

## Meeting 4: AI Feature Discussion

**AI Product Owner:** Next is the natural language submission feature. A donor types a request in plain language, for example:

> "I want to donate $15,000 to Red Cross for disaster relief."

**Donor Operations Manager:** Donors should not have to fill in a form if they already described what they want.

**AI Product Owner:** The AI service extracts three fields from the sentence: amount, organization, and purpose. It then auto-populates the grant form. The donor reviews the form and submits it. The AI does not submit anything on the donor's behalf.

**Compliance Officer:** The extracted values must still pass through the same validation rules as a manually typed form.

**AI Product Owner:** Confirmed. There is one validation path for every submission, regardless of how it was entered.

---

## Meeting 5: Development Planning

**AI Product Owner:** The development scope for this sprint includes six components:

- Login page
- Grant submission form
- Validation service
- AI risk assessment service
- Explain rejection service
- Audit history view

**Architect:** The validation service is built first because every other component depends on its results. The explain rejection service consumes the failed-rule details that the validation service produces.

**Donor Operations Manager:** The audit history should show each submission, its outcome, its risk level, and the rules that failed.

---

## Meeting 6: Testing Review

**QA Lead:** We ran the two core scenarios.

- **Positive scenario:** A valid grant request results in **Approved** and **Low Risk**.
- **Negative scenario:** An invalid grant request results in **Rejected** and **High Risk**, with the failed-rule details listed.

**Compliance Officer:** The failed-rule details are what make the rejection explainable. Those details feed the Explain Rejection feature.

**AI Product Owner:** Both scenarios behave as expected. We will rehearse the full demo flow next.

---

## Final Demo Rehearsal

**AI Product Owner:** The rehearsal runs in this order:

1. The user logs in successfully.
2. The user submits a valid grant, and the result is **Approved**.
3. The user submits an invalid grant, and the result is **Rejected**.
4. The user clicks **Explain Rejection**, and the AI generates an explanation based on the failed rules.
5. The user submits a grant through natural language, and the form is auto-populated from the sentence.

**Business Sponsor:** Let us run it end to end.

**QA Lead:** The rehearsal is complete. All five steps passed.

---

## Key Decisions

- The compliance rules are enforced by the deterministic validation engine, not by AI.
- AI is used for risk assessment, natural language extraction, and rejection explanations.
- Natural language submissions go through the same validation path as manual submissions.
- Every submission is recorded in the audit trail with its outcome and applied rules.

## Open Items

- The annual donor limit value must be confirmed and set as a configurable rule before development.
- The AI service must not submit a grant automatically. The donor always reviews and confirms the form.

## Demo Acceptance Criteria

| # | Step | Expected result |
|---|---|---|
| 1 | Log in | Login succeeds |
| 2 | Submit a valid grant (for example, $15,000 to an approved organization for a permitted purpose) | Approved, Low Risk |
| 3 | Submit an invalid grant (for example, an amount above $25,000 or an unapproved organization) | Rejected, High Risk, failed rules listed |
| 4 | Click Explain Rejection | AI-generated explanation referencing the failed rules |
| 5 | Enter "I want to donate $15,000 to Red Cross for disaster relief." | Form auto-populated with amount, organization, and purpose |

---

*End of transcript.*
