package com.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * The logged-in Rainbow shell: user avatar menu, logout, startup popups.
 * Locators checked against the live app (rb 2.181.4, /main/channels) on 2026-11-26.
 */
public class HomePage extends BasePage {

    private static final By USER_AVATAR = By.id("userAvatarMenu");
    // the clickable dropdown toggle wrapping the avatar (its own id is generated)
    private static final By USER_MENU_BUTTON = By.cssSelector("#userArea [role='button']");
    private static final By LOG_OUT = By.cssSelector("rb-dropdown-item[icon='logout'] [role='menuitem']");
    // "Log out - You will be disconnected..." confirmation, shown in the app's generic #popup
    private static final By LOG_OUT_CONFIRM = By.xpath("//*[@id='popup']//button[normalize-space()='Log out']");

    // "Collaboration offers" showcase opened after login; covers the whole page until closed
    private static final By OFFER_POPUP_CLOSE = By.cssSelector(".offer-showcase__close");
    // generic info popup ("Something went wrong ..."), e.g. camera/mic access; DriverFactory's fake media should prevent it
    private static final By INFO_POPUP_CLOSE = By.xpath("//*[@id='popup']//button[normalize-space()='Close']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    /** The app loads slowly after login: wait for the URL to leave /login and the avatar to show, then close startup popups. */
    @Step("Check the Rainbow home page is loaded")
    public boolean isLoaded() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(40))
                .until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        } catch (TimeoutException e) {
            return false;
        }
        if (!isUserAvatarShown()) {
            return false;
        }
        dismissStartupPopups();
        return true;
    }

    @Step("Check the user avatar is shown")
    public boolean isUserAvatarShown() {
        return isVisibleWithin(USER_AVATAR, 40);
    }

    /** Closes the popups Rainbow may open right after login; they block every click on the page. */
    @Step("Close startup popups")
    public void dismissStartupPopups() {
        if (isVisibleWithin(INFO_POPUP_CLOSE, 2)) {
            click(INFO_POPUP_CLOSE, "Info popup 'Close' button");
        }
        // the offer showcase opens a few seconds after the avatar
        if (isVisibleWithin(OFFER_POPUP_CLOSE, 8)) {
            click(OFFER_POPUP_CLOSE, "Offer showcase close button");
            isGone(OFFER_POPUP_CLOSE);
        }
    }

    @Step("Log out from the profile menu")
    public void logout() {
        click(USER_MENU_BUTTON, "User avatar / profile menu");
        click(LOG_OUT, "'Log out' menu item");
        click(LOG_OUT_CONFIRM, "'Log out' confirmation button");
    }
}
