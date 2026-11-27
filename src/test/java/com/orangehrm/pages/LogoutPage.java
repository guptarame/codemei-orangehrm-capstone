package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;

/**
 * TS_LOG_002: sole owner of all logout-flow DOM knowledge (user/profile
 * dropdown, Logout menu item). Named for the flow it tests, not a distinct
 * URL/screen - OrangeHRM's logout control lives in the authenticated header,
 * not on its own page, matching how {@code LoginPage} already owns one
 * screen's worth of interactions. Reports state and performs actions only -
 * this class contains no assertions; {@code stepdefinitions.LogoutSteps}
 * judges the result, matching the LoginPage/LoginSteps split.
 *
 * <p>Locators below were confirmed against the live page at the AC-001 URL
 * by a TASK-002-style spike: inspection date 2026-11-27, Chrome 158
 * (headless, via Selenium ChromeDriver 158.0.8127.88), observed post-login
 * URL {@code .../dashboard/index}. The dropdown's {@code oxd-userdropdown-link}
 * class is shared by all four menu items (About/Support/Change
 * Password/Logout), so the Logout item is targeted by its unique
 * {@code href="/web/index.php/auth/logout"} instead.
 */
public class LogoutPage extends BasePage {

    private static final By USER_DROPDOWN_TAB = By.className("oxd-userdropdown-tab");
    private static final By USER_DROPDOWN_MENU = By.cssSelector("ul.oxd-dropdown-menu[role='menu']");
    private static final By LOGOUT_LINK =
        By.cssSelector("a.oxd-userdropdown-link[href='/web/index.php/auth/logout']");

    /** TS_LOG_002: opens the user/profile dropdown and clicks the Logout menu item. */
    public void logout() {
        waitForVisible(USER_DROPDOWN_TAB).click();
        waitForVisible(USER_DROPDOWN_MENU);
        waitForVisible(LOGOUT_LINK).click();
    }

    /** TS_LOG_002: navigates the current session back one entry in browser history. */
    public void navigateBack() {
        driver.navigate().back();
    }

    /** TS_LOG_002: whether the authenticated-only user/profile dropdown tab is visible. */
    public boolean isUserDropdownTabVisible() {
        return isVisible(USER_DROPDOWN_TAB);
    }

    /**
     * TS_LOG_002/R3: navigates directly to the configured protected route,
     * confirmed live (2026-11-27 spike) to redirect a logged-out session back
     * to {@code /auth/login} rather than render the protected page - proof
     * the session was actually invalidated server-side, not just that the
     * client UI stopped showing authenticated controls.
     */
    public void attemptProtectedRoute() {
        navigateTo(ConfigReader.getInstance().getDashboardUrl());
    }
}
