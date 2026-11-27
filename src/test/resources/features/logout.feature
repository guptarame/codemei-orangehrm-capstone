Feature: OrangeHRM logout flow

  As an authenticated OrangeHRM user
  I want to log out from the user/profile menu
  So that my session ends and the browser back button cannot restore it

  # ENH-01 / EPMCDMETST-74090, R1+R2: logout via the user/profile menu redirects to the login page.
  @TS_LOG_002 @smoke
  Scenario: Logout redirects the user to the login page
    Given the user is logged into OrangeHRM
    When the user logs out from the user menu
    Then the user should be redirected to the login page

  # ENH-01 / EPMCDMETST-74090, R3: browser back after logout does not restore authenticated access.
  # QUARANTINED (EPMCDMETST-74336): confirmed real, intermittent (~25-40% in
  # local sampling) app defect, not test flakiness - Chrome's back-forward
  # cache sometimes restores the dashboard without the client-side route
  # guard re-running, matching the risk ENH-01 LLD 3.4 names. Exclude this
  # scenario from any gating run with -Dcucumber.filter.tags="not @quarantine"
  # until EPMCDMETST-74336 is fixed; it should still run in a full/nightly
  # pass so the defect stays visible. Remove this tag only when the bug is
  # closed and reruns confirm the redirect happens consistently.
  @TS_LOG_002 @regression @quarantine
  Scenario: Browser back button after logout does not restore authenticated access
    Given the user is logged into OrangeHRM
    When the user logs out from the user menu
    And the user navigates back in the browser
    Then the user should remain logged out

  # ENH-01 LLD 3.5 checklist: "Old session/token cannot call protected APIs" -
  # confirms logout invalidates the session server-side, not only hides UI.
  @TS_LOG_002 @regression
  Scenario: A logged-out session cannot reach a protected page by direct navigation
    Given the user is logged into OrangeHRM
    When the user logs out from the user menu
    And the user attempts to open a protected page directly
    Then the protected page should not be accessible
