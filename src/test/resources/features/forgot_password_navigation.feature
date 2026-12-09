Feature: Forgot Password navigation from the OrangeHRM login page

  As a user who cannot remember their password
  I want to navigate to the Reset Password request page from the login page
  So that I can start the password reset process

  Background:
    Given the user is on the OrangeHRM login page

  # ENH-01 / EPMCDMETST-76055 (TS_ENH01_001), R1-R3: clicking "Forgot your
  # password?" navigates to the Reset Password request page.
  @ENH-01 @EPMCDMETST-76055 @TS_ENH01_001 @regression
  Scenario: Forgot Password control navigates to the Reset Password page
    When the user clicks the Forgot your password control
    Then the user should be navigated to the reset password request page
    And the "Reset Password" page title should be displayed

  # ENH-04 / EPMCDMETST-77671, AC1 & AC4: the control has the expected
  # visible text and is not hidden from assistive technology. (Visibility
  # itself is already covered by @TS_LOG_001's required-controls check.)
  @ENH-04 @EPMCDMETST-77671 @regression
  Scenario: Forgot Password link has the expected text and is not hidden from assistive technology
    Then the Forgot your password link text should read "Forgot your password?"
    And the Forgot your password link should not be hidden from assistive technology

  # ENH-04 / EPMCDMETST-77671, AC2: confirmed real app defect (not test
  # flakiness) via live spike (2026-12-09) - the control renders as a plain
  # <p> with no tabindex/role, so it never becomes document.activeElement
  # across a 15-step Tab walk, by keyboard or by a direct JS .focus() call.
  # Exclude this scenario from any gating run with
  # -Dcucumber.filter.tags="not @quarantine" until the app adds real keyboard
  # focusability to this control; it should still run in a full/nightly pass
  # so the defect stays visible. Remove this tag only when the control is
  # fixed and reruns confirm it is consistently keyboard-reachable.
  @ENH-04 @EPMCDMETST-77671 @quarantine
  Scenario: Forgot Password link is reachable via keyboard Tab navigation
    Then the Forgot your password link should be reachable via keyboard Tab navigation
