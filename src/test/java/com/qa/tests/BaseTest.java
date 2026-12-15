package com.qa.tests;

import com.qa.factory.DriverFactory;
import com.qa.listeners.AllureListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One browser per test (User A), quit after the test, pass or fail.
 *
 * alwaysRun = true on the configuration methods: without it TestNG skips them when a run is
 * filtered by groups (-Dgroups=... or a suite with &lt;groups&gt;).
 */
@Listeners(AllureListener.class)
public abstract class BaseTest {

    protected WebDriver driver;

    public WebDriver getDriver() {
        return driver;
    }

    /** Every open browser by label: the failure listener screenshots all of them. */
    public Map<String, WebDriver> getOpenDrivers() {
        Map<String, WebDriver> all = new LinkedHashMap<>();
        if (driver != null) {
            all.put("main", driver);
        }
        return all;
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void startBrowser(@Optional("firefox") String browser) {
        // -Dbrowser=chrome on the command line wins over the testng.xml parameter
        String chosen = System.getProperty("browser", browser);
        boolean headless = Boolean.getBoolean("headless");
        driver = DriverFactory.create(chosen, headless);
        if (!headless) {
            driver.manage().window().maximize();
        }
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (RuntimeException e) {
            System.err.println("Could not quit browser: " + e.getMessage());
        }
        driver = null;
    }
}
