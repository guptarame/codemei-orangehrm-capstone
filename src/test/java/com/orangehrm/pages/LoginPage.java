package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * TASK-007 (artifacts/impl-plan.md): sole owner of all FR-001 DOM knowledge
 * for the OrangeHRM login page (AD-002). Reports state only - this class
 * contains no assertions; {@code stepdefinitions.LoginSteps} judges the
 * result (AD-006).
 *
 * <p>Locators below were confirmed against the live page at the AC-001 URL
 * by the TASK-002 spike (not guessed): inspection date 2026-11-24, Chrome
 * 158 (headless, via Selenium ChromeDriver 158.0.8127.88), observed site
 * build "OrangeHRM OS 5.9". Each locator resolved to exactly one visible
 * element at inspection time; see the TASK-002 commit message for the full
 * inventory. The "Forgot your password?" control renders as a
 * {@code <p>} (not an {@code <a>}) inside {@code div.orangehrm-login-forgot}
 * - FR-001 only requires it to be visible. ENH-01 (EPMCDMETST-76055) adds
 * click navigation on this same control; see {@link #clickForgotPassword()}.
 */
public class LoginPage extends BasePage {

    // FR-001 - confirmed by TASK-002; see class-level inspection note above.
    private static final By LOGO = By.className("orangehrm-login-branding");
    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FORGOT_PASSWORD_LINK = By.className("orangehrm-login-forgot-header");
    private static final By FOOTER = By.className("orangehrm-login-footer");

    // ENH-01 - starting locator from approved Design (adjust only if AUT differs)
    private static final By INVALID_CREDENTIALS_BANNER_TEXT = By.cssSelector(".oxd-alert-content-text");

    /**
     * Short per-control visibility wait used only by
     * {@link #findMissingLoginControls()}. Deliberately shorter than the
     * configured default {@code explicit.wait}: {@link #open(String)} has
     * already waited for the Username field, establishing AC-001's "page
     * finished loading" precondition, so every other control should already
     * be visible by the time this check runs - a short wait still gives a
     * genuinely missing control room to be detected without inflating a
     * worst-case (all-missing) run to the sum of six full default timeouts.
     */
    private static final int SHORT_WAIT_SECONDS = 3;

    // FR-001 - human-readable control names, in the order AC-001 states them.
    private Map<String, By> requiredControls() {
        Map<String, By> controls = new LinkedHashMap<>();
        controls.put("company logo/branding banner", LOGO);
        controls.put("Username field", USERNAME_INPUT);
        controls.put("Password field", PASSWORD_INPUT);
        controls.put("Login button", LOGIN_BUTTON);
        controls.put("Forgot your password? link", FORGOT_PASSWORD_LINK);
        controls.put("footer (copyright and social links)", FOOTER);
        return controls;
    }

    /**
     * Navigates to {@code baseUrl} and waits for the Username field,
     * establishing AC-001's "page finishes loading" precondition before any
     * control check runs (AD-003).
     */
    public void open(String baseUrl) {
        navigateTo(baseUrl);
        waitForVisible(USERNAME_INPUT);
    }

    /**
     * FR-001: evaluates all six required controls independently - one
     * visibility check per control, each with its own short wait, with no
     * short-circuiting - and returns the human-readable names of the
     * controls that are not visible (AD-006). An empty list means AC-001's
     * "all controls visible" outcome holds.
     */
    public List<String> findMissingLoginControls() {
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, By> control : requiredControls().entrySet()) {
            if (!isVisible(control.getValue(), SHORT_WAIT_SECONDS)) {
                missing.add(control.getKey());
            }
        }
        return missing;
    }

    /** FR-001: the Username field's {@code placeholder} attribute value, for the step layer to compare. */
    public String getUsernamePlaceholder() {
        return readAttribute(USERNAME_INPUT, "placeholder");
    }

    /** FR-001: the Password field's {@code placeholder} attribute value, for the step layer to compare. */
    public String getPasswordPlaceholder() {
        return readAttribute(PASSWORD_INPUT, "placeholder");
    }

    /** TS_LOG_002: fills in the Username/Password fields and submits the login form. */
    public void submitCredentials(String username, String password) {
        waitForVisible(USERNAME_INPUT).sendKeys(username);
        waitForVisible(PASSWORD_INPUT).sendKeys(password);
        waitForVisible(LOGIN_BUTTON).click();
    }

    /** TS_LOG_002: whether the Username field (the login page's own precondition check) is visible. */
    public boolean isUsernameInputVisible() {
        return isVisible(USERNAME_INPUT);
    }

    /**
     * TS_LOG_002/AC2: waits for the current URL to contain {@code /auth/login},
     * confirmed live (2026-11-27 spike) to be the real post-logout URL - stronger
     * than {@link #isUsernameInputVisible()} alone, which a stale cached DOM could satisfy.
     */
    public boolean isOnLoginUrl() {
        return waitForUrlContains("/auth/login");
    }

    /** ENH-01: waits for the invalid-credentials banner text element to be visible and returns its normalized text. */
    public String readInvalidCredentialsBannerText() {
        String raw = waitForVisible(INVALID_CREDENTIALS_BANNER_TEXT).getText();
        return raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    }

    /**
     * ENH-01 (EPMCDMETST-76055)/R1: clicks the "Forgot your password?" control,
     * triggering navigation to the Reset Password request page.
     */
    public void clickForgotPassword() {
        waitForVisible(FORGOT_PASSWORD_LINK).click();
    }

    /** ENH-04 (EPMCDMETST-77671)/AC1: the Forgot Password control's visible text, trimmed. */
    public String getForgotPasswordLinkText() {
        String raw = waitForVisible(FORGOT_PASSWORD_LINK).getText();
        return raw == null ? "" : raw.trim();
    }

    /** ENH-04 (EPMCDMETST-77671)/AC4: the control's {@code aria-hidden} attribute, or {@code null} if absent. */
    public String getForgotPasswordLinkAriaHidden() {
        return waitForVisible(FORGOT_PASSWORD_LINK).getDomAttribute("aria-hidden");
    }

    /**
     * ENH-04 (EPMCDMETST-77671)/AC2: walks Tab focus from the page body up to
     * {@code maxTabs} times and reports whether the Forgot Password control
     * ever becomes {@code document.activeElement}. Confirmed via a live spike
     * (2026-12-09) that it renders as a plain {@code <p>} with no
     * {@code tabindex}/{@code role}, so it is expected to never be reached -
     * see the {@code @quarantine} scenario in
     * {@code forgot_password_navigation.feature} that exercises this.
     */
    public boolean isForgotPasswordLinkReachableViaTab(int maxTabs) {
        WebElement link = waitForVisible(FORGOT_PASSWORD_LINK);
        WebElement body = driver.findElement(By.tagName("body"));
        body.click();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);
        for (int i = 0; i < maxTabs; i++) {
            actions.sendKeys(Keys.TAB).perform();
            Boolean isActive = (Boolean) js.executeScript("return document.activeElement === arguments[0];", link);
            if (Boolean.TRUE.equals(isActive)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Dispatches a real {@code paste} {@code ClipboardEvent} (with a
     * {@code DataTransfer} carrying {@code text}) at the Password field,
     * then - only if nothing on the page called {@code preventDefault()} on
     * it - inserts {@code text} via the input's native value setter so a
     * Vue/React-style controlled input picks it up. This exercises the same
     * event path a real OS-level paste would hit (so an existing
     * paste-blocking handler would still be honored) without depending on
     * the OS clipboard or a focused desktop session, which a headless CI
     * runner (no X11/Toolkit) does not have.
     *
     * @return {@code true} if the paste event was not blocked (no handler
     *     called {@code preventDefault()}), {@code false} if it was -
     *     the step layer asserts this directly instead of inferring it
     *     from the resulting field value.
     */
    public boolean pasteIntoPasswordField(String text) {
        WebElement passwordField = waitForVisible(PASSWORD_INPUT);
        return (Boolean) ((JavascriptExecutor) driver).executeScript(
            "var el = arguments[0], text = arguments[1];"
                + "el.focus();"
                + "var dataTransfer = new DataTransfer();"
                + "dataTransfer.setData('text/plain', text);"
                + "var pasteEvent = new ClipboardEvent('paste', {clipboardData: dataTransfer, bubbles: true, cancelable: true});"
                + "var notBlocked = el.dispatchEvent(pasteEvent);"
                + "if (notBlocked) {"
                + "  var nativeValueSetter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;"
                + "  nativeValueSetter.call(el, text);"
                + "  el.dispatchEvent(new Event('input', {bubbles: true}));"
                + "}"
                + "return notBlocked;",
            passwordField, text);
    }

    /** The Password field's live {@code value} property (not the static HTML attribute) after typing or pasting. */
    public String getPasswordFieldValue() {
        return readProperty(PASSWORD_INPUT, "value");
    }
}
