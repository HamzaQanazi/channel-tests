package com.qa.factory;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * Simple Factory: the only place that knows how to build each browser.
 * To support a new browser, add one entry to BROWSERS.
 */
public final class DriverFactory {

    private static final Map<String, Function<Boolean, WebDriver>> BROWSERS = Map.of(
        "chrome", DriverFactory::chrome,
        "firefox", DriverFactory::firefox
    );

    private DriverFactory() {
    }

    public static WebDriver create(String browser, boolean headless) {
        Function<Boolean, WebDriver> maker = BROWSERS.get(browser.trim().toLowerCase(Locale.ROOT));
        if (maker == null) {
            throw new IllegalArgumentException(
                "Unsupported browser '" + browser + "': use one of " + new TreeSet<>(BROWSERS.keySet()));
        }
        return maker.apply(headless);
    }

    private static WebDriver chrome(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        // Rainbow asks for notification permission; a native prompt would block clicks
        options.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.notifications", 2));
        // fake camera/mic: without media devices Rainbow opens a "can't access your camera or microphone" popup
        options.addArguments("--use-fake-ui-for-media-stream", "--use-fake-device-for-media-stream");
        if (headless) {
            // fixed size: headless has no screen to maximize to; the two flags keep Chrome stable in Linux containers
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver firefox(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference("permissions.default.desktop-notification", 2);
        // fake camera/mic, same reason as in chrome()
        options.addPreference("media.navigator.streams.fake", true);
        options.addPreference("media.navigator.permission.disabled", true);
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }
}
