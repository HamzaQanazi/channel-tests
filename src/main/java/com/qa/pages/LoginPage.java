package com.qa.pages;

import com.qa.config.ConfigReader;
import com.qa.config.User;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/**
 * Rainbow login: step 1 email (#username) -> step 2 password (#authPwd).
 * Locators below were checked against the live page (web.openrainbow.net, rb 2.182.3) on 2026-11-26.
 *
 * Both steps are submitted with Enter, not by clicking the button: when Selenium types, the
 * Continue/Connect button keeps aria-disabled="true" and ignores clicks, while Enter submits the
 * form exactly as a keyboard user would.
 */
public class LoginPage extends BasePage {

    private static final By EMAIL = By.id("username");
    private static final By PASSWORD = By.id("authPwd");
    // button ids are button-<uuid> and change per load, so buttons are found by their text
    private static final By CONTINUE = By.xpath("//button[normalize-space()='Continue']");
    // "Incorrect username or password" shows in this block under the password field
    private static final By LOGIN_ERROR = By.cssSelector(".authWindowContent__inputErrorMessage");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the Rainbow login page")
    public LoginPage open() {
        driver.get(ConfigReader.get("rainbow.url", "https://web.openrainbow.net/"));
        visible(EMAIL, "Login email field");
        return this;
    }

    @Step("Log in as {0}")
    public void loginAs(User user) {
        login(user.email(), user.password());
    }

    public void login(String email, String password) {
        enterEmail(email);
        submitEmail();
        enterPassword(password);
        submitPassword();
    }

    @Step("Enter email '{0}'")
    public void enterEmail(String email) {
        type(EMAIL, email, "Login email field");
    }

    @Step("Submit the email step")
    public void submitEmail() {
        visible(EMAIL, "Login email field").sendKeys(Keys.ENTER);
    }

    public void enterPassword(String password) {
        // not @Step: Allure would write the password argument into allure-results
        Allure.step("Enter password");
        type(PASSWORD, password, "Login password field");
    }

    @Step("Submit the password step")
    public void submitPassword() {
        visible(PASSWORD, "Login password field").sendKeys(Keys.ENTER);
    }

    @Step("Check the password step is shown")
    public boolean isPasswordStepShown() {
        return isVisibleWithin(PASSWORD, 10);
    }

    @Step("Check the email step is shown")
    public boolean isEmailStepShown() {
        return isVisibleWithin(EMAIL, 20);
    }

    @Step("Check the login error is shown")
    public boolean isLoginErrorShown() {
        // the server check shows "Connection in progress" for a few seconds before the error
        return isVisibleWithin(LOGIN_ERROR, 30);
    }

    @Step("Check a validation message is shown")
    public boolean isValidationMessageShown() {
        return isDisplayedNow(LOGIN_ERROR);
    }

    @Step("Check the Continue button is enabled")
    public boolean isContinueEnabled() {
        return isEnabled(CONTINUE, "Login 'Continue' button");
    }

    @Step("Check the browser is on the login page")
    public boolean isOnLoginPage() {
        return driver.getCurrentUrl().contains("/login");
    }
}
