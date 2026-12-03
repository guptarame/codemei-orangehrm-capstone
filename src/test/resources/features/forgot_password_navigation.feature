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
