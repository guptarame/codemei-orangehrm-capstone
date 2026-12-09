Feature: Password field paste behavior on the OrangeHRM login page

  As a user who relies on a password manager or a copied generated password
  I want to paste my password into the Password field on the OrangeHRM login page
  So that I am not forced to retype a long or complex password manually

  Background:
    Given the user is on the OrangeHRM login page

  # Confirmed via live inspection of the served app bundle at
  # https://opensource-demo.orangehrmlive.com: the Password input has no
  # paste-blocking handler (no onpaste/preventDefault), so a real OS-level
  # paste is expected to populate the field like any standard input.
  @TS_LOG_003 @regression @password-paste
  Scenario: Pasting a password into the Password field is allowed
    When the user pastes "dummy-paste-test-value" into the Password field
    Then the Password field value should be "dummy-paste-test-value"
