package com.qa.listeners;

import com.qa.tests.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IConfigurationListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.util.Map;

public class AllureListener implements ITestListener, IConfigurationListener {

    /** A failed @BeforeMethod (e.g. the login in setup) would otherwise leave no screenshot at all. */
    @Override
    public void onConfigurationFailure(ITestResult result) {
        onTestFailure(result);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (!(result.getInstance() instanceof BaseTest test)) {
            return;
        }
        // multi-user tests have one browser per user: the failure may be visible in any of them
        for (Map.Entry<String, WebDriver> entry : test.getOpenDrivers().entrySet()) {
            attachScreenshot(entry.getKey(), entry.getValue());
        }
    }

    private static void attachScreenshot(String label, WebDriver driver) {
        if (!(driver instanceof TakesScreenshot camera)) {
            return;
        }
        try {
            byte[] png = camera.getScreenshotAs(OutputType.BYTES);
            Allure.attachment("Failure screenshot (" + label + ")", "image/png", new ByteArrayInputStream(png),
                AttachmentOptions.withFileExtension(".png"));
        } catch (RuntimeException e) {
            // browser already gone: skip the screenshot, never mask the real failure
            System.err.println("Could not take failure screenshot (" + label + "): " + e.getMessage());
        }
    }
}
