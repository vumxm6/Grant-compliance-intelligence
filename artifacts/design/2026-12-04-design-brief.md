# UI design brief — SP-09 Login, grant submission form, result view

| Field | Value |
|-------|-------|
| **Date** | 2026-12-04 |
| **SP item** | SP-09 (`artifacts/sprints/S1-plan.md`, Approved 2026-12-04) |
| **Reference URL** | none: operator screenshot supplied in session instead of a website URL |
| **Capture** | `artifacts/design/2026-12-04-reference-capture.png` (operator screenshot, 489x321, login screen only; the source site is unknown) |
| **Mockup** | `artifacts/design/2026-12-04-sp09-login-grant-form-result-mockup.png` |
| **Viewport** | desktop (default; none given) |
| **Confidence** | medium: the reference covers only the login screen; the form and result frames apply the same visual language |

## Visible reference elements (what the screenshot shows)

- Full-bleed dark teal gradient background with a soft, blurred light area at the upper right.
- Heading in uppercase, light weight, wide letter-spacing, pale teal-white, centered above the card.
- A dark, near-black teal card with square corners and no visible border.
- Two stacked inputs. Each has a light grey square icon block on the left (person, padlock) and a slightly darker grey field with grey placeholder text.
- A row with a checkbox "Remember me" (left) and an italic "Forgot Password?" link (right).
- A full-width primary button in muted teal with bold uppercase wide-tracked white text.

## Layout regions

| Region | Purpose | Cited AC |
|--------|---------|----------|
| Frame 1: heading, username input, password input, login failure message slot, login button | Mock login with the single admin account | FR-001; AC-001, AC-011 |
| Frame 2: grant amount, grantee organization, purpose (multi-line), field error message slot, submit button | Grant submission form with the three captured fields | FR-002; BR-007 and AC-006 for the same validation path |
| Frame 3: outcome badge (Approved or Rejected), risk level badge (Low or High), failed-rules list (Rejected only) | Show the result of a submission | FR-004, FR-005, FR-006; AC-002, AC-003, AC-012, AC-014; BR-010 |
| Frame 3: empty risk slot when risk could not be assessed | Outcome still shown if the AI is unavailable | DQ-API-02 (open) |

Labels in the mockup other than the BRD terms Outcome, Risk level, Failed rules, Approved, Rejected, Low and High are `[Label]` placeholders. Those terms come from the BRD (FR-004..FR-006).

## Style notes (from reference)

- Typography: geometric sans-serif, as the reference suggests (a Montserrat-like face). Headings uppercase, light weight, letter-spacing about 0.28em. Buttons bold uppercase, letter-spacing about 0.22em. Mockup used the system font Segoe UI; the final font is a gap (below).
- Color (approximate, sampled by eye): background gradient from about `#3a8590` (light area) to `#0f2d34`; card `#0e2226`; input field `#cdcdcd`, icon block `#dcdcdc`, placeholder grey `#6b7274`; primary button `#4c7f88`. Status colors are not in the reference: Rejected/High red `#8d3b33`, Approved/Low green `#2f7a5b` were added so outcomes read at a glance. Confirm them.
- Spacing: card inset about 44px from the screen edge, 22px between fields, 44px field height, 46px button height at the 560px frame width.

## Deliberately omitted from the reference

- "Remember me" and "Forgot Password?": the BRD scopes a mock login with no registration or password reset (DQ-006, FR-001).
- The reference's "Email ID" label: the BRD describes a single admin account, not an email login, so the field is `[Username]`.

## Not in this mockup (other SP items)

- Natural language input and auto-populate (SP-11).
- Explain Rejection button and explanation panel, audit history view (SP-10).

## Open gaps

| ID | Gap | Owner |
|----|-----|-------|
| UIG-01 | All visible copy except the BRD terms above (titles, field labels, button text, error messages) is not specified | AI Product Owner |
| UIG-02 | The reference is one login screenshot from an unknown site. The form and result frames are extrapolated and need design review | AI Product Owner / frontend-agent |
| UIG-03 | Font and exact colors; status colors for Approved/Rejected and Low/High are proposals | AI Product Owner |
| UIG-04 | Amount display and currency symbol (DQ-014); input rules and error messages for empty, zero, negative or oversize values (DQ-API-04) | Compliance Officer / Donor Operations Manager |
| UIG-05 | Result view when the AI is unavailable: the mockup shows an empty risk slot only (DQ-API-02) | AI Product Owner |
| UIG-06 | Navigation, logout, session-expiry behavior and the app shell are not specified; none are drawn | AI Product Owner / Architect |
| UIG-07 | Tablet and mobile viewports not requested; not designed | AI Product Owner |
| UIG-08 | Brand name, logo and accessibility requirements (contrast, focus states) not specified. The grey placeholder text on light grey in the reference is low contrast; check before build | AI Product Owner / frontend-agent |

**Output path:** `artifacts/design/2026-12-04-design-brief.md`
