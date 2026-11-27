package com.orangehrm.stepdefinitions;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.LogoutPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * TS_LOG_002: binds every step in the Logout feature to
 * {@code pages.LoginPage} and {@code pages.LogoutPage}. Contains assertions
 * and orchestration only - zero Selenium API calls and zero locators,
 * matching {@code LoginSteps}' convention.
 */
public class LogoutSteps {

    private final LoginPage loginPage = new LoginPage();
    private final LogoutPage logoutPage = new LogoutPage();

    @Given("the user is logged into OrangeHRM")
    public void theUserIsLoggedIntoOrangeHrm() {
        String baseUrl = ConfigReader.getInstance().getBaseUrl();
        loginPage.open(baseUrl);
        loginPage.submitCredentials(
            ConfigReader.getInstance().getLoginUsername(),
            ConfigReader.getInstance().getLoginPassword());
        assertTrue("Expected authenticated user menu to be visible after login",
            logoutPage.isUserDropdownTabVisible());
    }

    @When("the user logs out from the user menu")
    public void theUserLogsOutFromTheUserMenu() {
        logoutPage.logout();
    }

    // AC2: redirect, verified by URL (not just DOM state a stale cache could satisfy).
    @Then("the user should be redirected to the login page")
    public void theUserShouldBeRedirectedToTheLoginPage() {
        assertTrue("Expected the browser URL to be the login page after logout",
            loginPage.isOnLoginUrl());
        assertTrue("Expected the Login page to be displayed after logout",
            loginPage.isUsernameInputVisible());
    }

    @When("the user navigates back in the browser")
    public void theUserNavigatesBackInTheBrowser() {
        logoutPage.navigateBack();
    }

    // AC3/R3: back navigation keeps the user on the login URL, and the
    // authenticated-only menu is gone.
    @Then("the user should remain logged out")
    public void theUserShouldRemainLoggedOut() {
        assertTrue("Expected the browser URL to remain the login page after back navigation",
            loginPage.isOnLoginUrl());
        assertFalse("Expected authenticated user menu to NOT be visible after logout",
            logoutPage.isUserDropdownTabVisible());
    }

    // ENH-01 LLD 3.5 checklist: "Old session/token cannot call protected APIs" -
    // proven by attempting the protected route directly, not just checking the UI.
    @When("the user attempts to open a protected page directly")
    public void theUserAttemptsToOpenAProtectedPageDirectly() {
        logoutPage.attemptProtectedRoute();
    }

    @Then("the protected page should not be accessible")
    public void theProtectedPageShouldNotBeAccessible() {
        assertTrue("Expected a direct navigation attempt to a protected route to redirect to the login page",
            loginPage.isOnLoginUrl());
    }
}
