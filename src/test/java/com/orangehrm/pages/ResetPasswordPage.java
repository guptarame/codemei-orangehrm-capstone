package com.orangehrm.pages;

import org.openqa.selenium.By;

/**
 * ENH-01 (EPMCDMETST-76055): sole owner of all DOM knowledge for the
 * Reset Password request page reached via {@code LoginPage.clickForgotPassword()}.
 * Reports state only - this class contains no assertions;
 * {@code stepdefinitions} judges the result, matching the
 * LoginPage/LoginSteps and LogoutPage/LogoutSteps split.
 *
 * <p>Locator confirmed against the live page at
 * {@code .../auth/requestPasswordResetCode} by a TASK-002-style spike:
 * inspection date 2026-12-03, Chrome 158 (headless, via Selenium
 * ChromeDriver 158.0.8127.107). The page title renders as
 * {@code <h6 class="oxd-text oxd-text--h6 orangehrm-forgot-password-title">Reset Password</h6>}
 * - {@code orangehrm-forgot-password-title} is unique to this element,
 * so it is used instead of the shared {@code oxd-text--h6} class alone.
 */
public class ResetPasswordPage extends BasePage {

    private static final By RESET_PASSWORD_TITLE = By.className("orangehrm-forgot-password-title");

    /**
     * ENH-01/R2: waits for the current URL to contain
     * {@code /auth/requestPasswordResetCode}, per the Confluence
     * Implementation Note to assert the URL path rather than a full URL
     * (avoids base-URL/environment brittleness).
     */
    public boolean isOnResetPasswordUrl() {
        return waitForUrlContains("/auth/requestPasswordResetCode");
    }

    /**
     * ENH-01/R3: waits for the page title element to be visible and returns
     * its text, for the step layer to compare against the exact expected
     * value "Reset Password".
     */
    public String getTitleText() {
        return waitForVisible(RESET_PASSWORD_TITLE).getText();
    }
}
