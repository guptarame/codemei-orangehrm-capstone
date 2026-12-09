# Orchestration Log

Append-only record of WF2-Codemie-Capstone pipeline runs (development -> code-review -> test-validation -> deployment -> documentation) against this repo.

## 2026-12-09 17:18 UTC - TS_LOG_003: Add coverage verifying password paste is allowed

- **PR:** https://github.com/guptarame/codemei-orangehrm-capstone/pull/3
- **Branch:** `test/TS-LOG-003-password-paste` -> `master`
- **Tag:** `@TS_LOG_003 @regression @password-paste` (internal tag; no Jira ticket - this verifies existing base login-page behavior, not a new approved enhancement, so none was invented)
- **Risk level:** Low - test-only change, no application/production code, no config changes, no breaking changes.

### Changes made

| File | Change |
|---|---|
| `src/test/java/com/orangehrm/pages/BasePage.java` | Added `readProperty(By, String)` - live DOM property read (e.g. an input's current `value`), alongside the existing `readAttribute()` (static HTML attribute) |
| `src/test/java/com/orangehrm/pages/LoginPage.java` | Added `pasteIntoPasswordField(String)` and `getPasswordFieldValue()` |
| `src/test/java/com/orangehrm/stepdefinitions/PasswordPasteSteps.java` | New - step definitions for the paste scenario (assertions/orchestration only, no Selenium calls, per repo convention) |
| `src/test/resources/features/password_paste.feature` | New - `@TS_LOG_003` scenario |

### Actions performed

1. **Development:** investigated two prior candidate enhancements (Show/Hide Password Toggle EPMCDMETST-77627, Caps Lock hint) via live DOM/app-bundle inspection of `https://opensource-demo.orangehrmlive.com` and found both describe UI controls that do not exist on the live AUT - correctly blocked, not implemented. Confirmed the Password field has no paste-blocking handler (DOM dump + `app.js` bundle search for `onpaste`/`preventDefault`: none found), so implemented real, verifiable test coverage for paste-is-allowed instead.
2. **Code review** (orangehrm-code-review-assistant): verdict REQUEST CHANGES, addressed:
   - Returned/asserted the paste-"not blocked" signal directly (`pasteIntoPasswordField` now returns a boolean, asserted in the step) instead of only inferring it from the resulting field value.
   - Declined one suggestion: switching assertions to JUnit 5 Jupiter - this repo's actual stack (confirmed in `pom.xml` and `TestRunner`'s `@RunWith(Cucumber.class)`) is JUnit 4 + `cucumber-junit`, not JUnit 5 Platform; the reviewer's own repo-browsing tool had no real access and guessed wrong.
   - Swapped the realistic-looking password literal (`P@ssw0rd!2026`) for an unambiguous dummy value (`dummy-paste-test-value`).
   - Re-verified green after fixes: `mvn test -Dcucumber.filter.tags="not @quarantine"` -> 6 scenarios, 22 steps, all passed.
3. **Test validation** (orangehrm-test-validation-assistant): requested 3x repeated isolated runs of the new tag to confirm determinism before giving a firm verdict. Ran `mvn test -Dcucumber.filter.tags="@password-paste"` three consecutive times: all 3 passed (1 scenario / 3 steps each, ~6-7s). One earlier transient `org.openqa.selenium.TimeoutException: Timed out receiving message from renderer` occurred during the suite-shared page-navigation `Given` step (not in this scenario's own logic) on a single run and did not recur across 4 total runs. **Verdict: PASS, no quarantine needed.**
4. **Deployment** (orangehrm-deployment-assistant): reviewed PR #3 description for completeness; this log entry created per its append-only logging requirement.

### Test evidence

| Run | Command | Result |
|---|---|---|
| Full gating suite (post-review-fixes) | `mvn test -Dcucumber.filter.tags="not @quarantine"` | 6 Scenarios (6 passed), 22 Steps (22 passed) |
| Isolated determinism check x3 | `mvn test -Dcucumber.filter.tags="@password-paste"` | 3/3 runs: 1 Scenario (1 passed), 3 Steps (3 passed) each |

### Known limitations

- The live demo AUT (`opensource-demo.orangehrmlive.com`) occasionally produces a transient renderer/navigation timeout on first page load, unrelated to this change. No retry/quarantine mitigation was added as part of this PR since it predates this change and did not recur across 4 runs; worth a separate follow-up if it becomes frequent.
- No Jira ticket exists for `@TS_LOG_003` by design (base-behavior verification, not a new enhancement).

### Release / Merge

- **Status:** MERGED
- **Merge commit:** `2546677ade97232ce46892f1766b0292bc156407`
- **Merged at:** 2026-12-09T17:23:30Z
- **Method:** merge commit (fast-forward), head branch deleted after merge

### Documentation / Closure

- Jira Story / Epic: N/A by design (internal `@TS_LOG_003` tag, no approved-enhancement ticket - see "Ticket / Traceability" above).
- Confluence Plan & Design: N/A - not applicable for this change (no Jira-backed enhancement).
- Developer unit tests: N/A - this is an E2E BDD change; no unit-test layer involved.
- All other sections (requirement, implementation, files changed, code review, QA/test evidence, known limitations) are recorded above.

### Outcome

**All WF2-Codemie-Capstone pipeline stages complete: development -> code-review -> test-validation -> deployment -> documentation/closure.** PR #3 merged to `master`.

## 2026-12-09 18:21 UTC - ENH-04: Add Forgot Password link text/a11y coverage (EPMCDMETST-77671)

- **PR:** https://github.com/guptarame/codemei-orangehrm-capstone/pull/4
- **Branch:** `test/ENH-04-forgot-password-link-a11y` -> `master`
- **Tag:** `@ENH-04 @EPMCDMETST-77671` (approved enhancement; Confluence pages 32211022 / 32145521 / 32178266)
- **Risk level:** Low - test-only change, no application/production code, no config changes, no breaking changes. One new scenario is `@quarantine` by design.

### Changes made

| File | Change |
|---|---|
| `src/test/java/com/orangehrm/pages/LoginPage.java` | Added `getForgotPasswordLinkText()`, `getForgotPasswordLinkAriaHidden()`, `isForgotPasswordLinkReachableViaTab(int)` |
| `src/test/java/com/orangehrm/stepdefinitions/ForgotPasswordNavigationSteps.java` | Added 3 new step definitions (assertions/orchestration only) |
| `src/test/resources/features/forgot_password_navigation.feature` | Added 2 new scenarios (1 passing, 1 `@quarantine`); fixed an accidental text corruption in the feature description ("So tan start..." -> "So that I can start...") introduced outside this change |

### Actions performed

1. **Development:** Jira EPMCDMETST-77671 (ENH-04) approved AC2 ("link reachable via keyboard Tab navigation") for the existing, already-partially-tested "Forgot your password?" control. A live Selenium spike against the real demo site confirmed the control is a plain `<p>` with no `tabindex`/`role` - it never receives focus via a 15-step Tab walk or a direct JS `.focus()` call. AC1 (exact text) and AC4 (not `aria-hidden`) were confirmed true and implemented as a normal passing scenario. AC2 was implemented as a new `@quarantine`-tagged scenario (same convention as the existing `logout.feature` block for EPMCDMETST-74336), verified to actually fail when run - a real, live-exercised signal, not dead code. The Enter-key-activation idea from an earlier draft was dropped entirely since focus can never be reached.
2. **Code review** (orangehrm-code-review-assistant): verdict CHANGES REQUESTED, addressed:
   - Hardened `isForgotPasswordLinkReachableViaTab` to compare focus via in-page JS identity (`document.activeElement === arguments[0]`) instead of `WebElement.equals()` against a JS-returned `Object`, and switched to `Actions.sendKeys(TAB)` instead of `body.sendKeys(TAB)`. Re-verified against the live app: result unchanged (link still unreachable, as expected) - confirms the original result wasn't a false negative, but removes a theoretical cross-proxy equality risk for future reuse.
   - Improved the `aria-hidden` assertion message to include the actual value.
   - Declined one suggestion (trim the page-object Javadoc's defect narrative) since narrative, dated, spike-referencing Javadoc is this repo's existing convention throughout `LoginPage`/`BasePage`.
   - Noted as a non-issue: the reviewer flagged the new scenarios having no `Given` step, but the feature file's `Background` block (unchanged, outside the diff hunk it saw) already supplies `Given the user is on the OrangeHRM login page` for every scenario.
3. **Test validation** (orangehrm-test-validation-assistant): verdict PASS, proceed. Evidence: full gating suite `not @quarantine` -> 7 Scenarios (7 passed), 25 Steps (25 passed); isolated `@ENH-04 and not @quarantine` run 3x -> 3/3 passed; isolated `@quarantine and @ENH-04` run 3x -> 3/3 failed with the identical assertion each time (confirming the quarantined check is a consistent, repeatable defect signal, not flakiness).
4. **Deployment** (this entry): PR #4 description was already standardized at creation time; this log entry added.

### Test evidence

| Run | Command | Result |
|---|---|---|
| Full gating suite | `mvn test -Dcucumber.filter.tags="not @quarantine"` | 7 Scenarios (7 passed), 25 Steps (25 passed) |
| Isolated gating-scenario check x3 | `mvn test -Dcucumber.filter.tags="@ENH-04 and not @quarantine"` | 3/3 runs passed (1 Scenario / 3 Steps each) |
| Isolated quarantine-scenario check x3 | `mvn test -Dcucumber.filter.tags="@quarantine and @ENH-04"` | 3/3 runs failed identically (1 Scenario / 1 Step, same assertion each time) |

### Known limitations

- AC2 (keyboard reachability) is a real, confirmed accessibility defect on the live demo site, not a test issue. Quarantined per repo convention; remove the tag only when the control becomes genuinely keyboard-focusable and reruns confirm it.

### Release / Merge

- **Status:** MERGED
- **Merge commit:** `9815b826d30e552444a2efd13fe6627aad49f97e`
- **Merged at:** 2026-12-09T18:31:54Z
- **Method:** merge commit (fast-forward), head branch deleted after merge
- **CI:** `Gate: Cucumber (not @quarantine)` passed on both pushes; `Quarantine: Cucumber (@quarantine) (non-gating)` failed as expected (now covers both the pre-existing EPMCDMETST-74336 logout defect and this change's new ENH-04 keyboard-reachability defect) - non-gating, `continue-on-error: true` by design.

### Documentation / Closure

- Jira Story: EPMCDMETST-77671 (ENH-04 - Forgot Password Link Validation, approved).
- Confluence Plan & Design: Enhancement (32211022), Implementation Plan (32145521), Architecture Design (32178266).
- Developer unit tests: N/A - this is an E2E BDD change; no unit-test layer involved.
- All other sections (requirement, implementation, files changed, code review, QA/test evidence, known limitations) are recorded above.

### Outcome

**All WF2-Codemie-Capstone pipeline stages complete: development -> code-review -> test-validation -> deployment -> documentation/closure.** PR #4 merged to `master`.
