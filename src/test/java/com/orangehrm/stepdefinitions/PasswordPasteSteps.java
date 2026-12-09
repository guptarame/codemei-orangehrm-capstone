package com.orangehrm.stepdefinitions;

import com.orangehrm.pages.LoginPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Binds the password-paste scenario to {@code pages.LoginPage}. Contains
 * assertions and orchestration only - zero Selenium API calls and zero
 * locators, matching the LoginSteps/ForgotPasswordNavigationSteps convention.
 */
public class PasswordPasteSteps {

    private final LoginPage loginPage = new LoginPage();

    @When("the user pastes {string} into the Password field")
    public void theUserPastesIntoThePasswordField(String password) {
        assertTrue("Paste event was blocked (a preventDefault() handler intercepted it)",
            loginPage.pasteIntoPasswordField(password));
    }

    @Then("the Password field value should be {string}")
    public void thePasswordFieldValueShouldBe(String expectedValue) {
        assertEquals(expectedValue, loginPage.getPasswordFieldValue());
    }
}
