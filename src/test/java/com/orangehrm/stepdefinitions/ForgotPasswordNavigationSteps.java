package com.orangehrm.stepdefinitions;

import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.ResetPasswordPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * ENH-01 (EPMCDMETST-76055)/TS_ENH01_001: binds the Forgot Password
 * navigation scenario to {@code pages.LoginPage} and
 * {@code pages.ResetPasswordPage}. Contains assertions and orchestration
 * only - zero Selenium API calls and zero locators, matching the
 * LoginSteps/LogoutSteps convention. Reuses {@code LoginSteps}'
 * {@code Given the user is on the OrangeHRM login page} step via shared
 * Cucumber glue instead of redefining it.
 */
public class ForgotPasswordNavigationSteps {

    private final LoginPage loginPage = new LoginPage();
    private final ResetPasswordPage resetPasswordPage = new ResetPasswordPage();

    @When("the user clicks the Forgot your password control")
    public void theUserClicksTheForgotYourPasswordControl() {
        loginPage.clickForgotPassword();
    }

    // ENH-01/R2 (per approved scope: URL contains /auth/requestPasswordResetCode only)
    @Then("the user should be navigated to the reset password request page")
    public void theUserShouldBeNavigatedToTheResetPasswordRequestPage() {
        assertTrue("Expected URL to contain /auth/requestPasswordResetCode after clicking Forgot your password.",
            resetPasswordPage.isOnResetPasswordUrl());
    }

    // ENH-01/R3
    @Then("the \"Reset Password\" page title should be displayed")
    public void theResetPasswordPageTitleShouldBeDisplayed() {
        assertEquals("Reset Password", resetPasswordPage.getTitleText());
    }

    @Then("the Forgot your password link text should read \"Forgot your password?\"")
    public void theForgotYourPasswordLinkTextShouldReadForgotYourPassword() {
        assertEquals("Forgot your password?", loginPage.getForgotPasswordLinkText());
    }

    @Then("the Forgot your password link should not be hidden from assistive technology")
    public void theForgotYourPasswordLinkShouldNotBeHiddenFromAssistiveTechnology() {
        String ariaHidden = loginPage.getForgotPasswordLinkAriaHidden();
        assertFalse("Expected Forgot Password link not to be aria-hidden=\"true\", but aria-hidden was: " + ariaHidden,
            ariaHidden != null && ariaHidden.trim().equalsIgnoreCase("true"));
    }

    @Then("the Forgot your password link should be reachable via keyboard Tab navigation")
    public void theForgotYourPasswordLinkShouldBeReachableViaKeyboardTabNavigation() {
        assertTrue("Expected the Forgot Password link to receive keyboard focus via Tab navigation.",
            loginPage.isForgotPasswordLinkReachableViaTab(15));
    }
}
