package com.qa.pages;

import com.qa.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Shared explicit-wait helpers. Rainbow is an Angular app that re-renders often, so every action
 * re-finds its element inside the wait and retries on stale / intercepted / not-yet-present elements.
 * A timeout is rethrown with what was being looked for, so the report says "Login 'Continue' button
 * not clickable" instead of a bare locator dump.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final Duration timeout;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.timeout = Duration.ofSeconds(ConfigReader.getInt("timeout.seconds", 20));
        this.wait = new WebDriverWait(driver, timeout);
    }

    protected WebElement visible(By locator, String what) {
        try {
            return waitIgnoringFlakes().until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw timeout(what + " not visible", locator, e);
        }
    }

    protected WebElement present(By locator, String what) {
        try {
            return waitIgnoringFlakes().until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException e) {
            throw timeout(what + " not present in the page", locator, e);
        }
    }

    protected void click(By locator, String what) {
        try {
            waitIgnoringFlakes().until(d -> {
                WebElement element = d.findElement(locator);
                if (!element.isDisplayed() || !element.isEnabled()) {
                    return false;
                }
                element.click();
                return true;
            });
        } catch (TimeoutException e) {
            throw timeout(what + " not clickable", locator, e);
        }
    }

    protected void type(By locator, String text, String what) {
        try {
            waitIgnoringFlakes().until(d -> {
                WebElement element = d.findElement(locator);
                if (!element.isDisplayed()) {
                    return false;
                }
                element.clear();
                element.sendKeys(text);
                return true;
            });
        } catch (TimeoutException e) {
            throw timeout("Could not type into " + what, locator, e);
        }
    }

    protected String text(By locator, String what) {
        return visible(locator, what).getText().trim();
    }

    /** Waits up to {@code seconds} for the element to show; returns false instead of throwing. */
    protected boolean isVisibleWithin(By locator, long seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits for the element to be gone or hidden; returns false if it is still shown after the timeout. */
    protected boolean isGone(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Immediate check, no waiting: for "is it there right now" after the page has settled. */
    protected boolean isDisplayedNow(By locator) {
        try {
            List<WebElement> found = driver.findElements(locator);
            return !found.isEmpty() && found.get(0).isDisplayed();
        } catch (StaleElementReferenceException | NoSuchElementException e) {
            return false;
        }
    }

    /** Enabled = no disabled attribute and no aria-disabled="true" (Rainbow uses both). */
    protected boolean isEnabled(By locator, String what) {
        WebElement element = present(locator, what);
        return element.isEnabled() && !"true".equals(element.getDomAttribute("aria-disabled"));
    }

    private WebDriverWait waitIgnoringFlakes() {
        WebDriverWait w = new WebDriverWait(driver, timeout);
        w.ignoring(StaleElementReferenceException.class)
            .ignoring(NoSuchElementException.class)
            .ignoring(ElementClickInterceptedException.class)
            .ignoring(ElementNotInteractableException.class);
        return w;
    }

    private TimeoutException timeout(String message, By locator, TimeoutException cause) {
        return new TimeoutException(message + " after " + timeout.toSeconds() + "s (" + locator + ")", cause);
    }
}
