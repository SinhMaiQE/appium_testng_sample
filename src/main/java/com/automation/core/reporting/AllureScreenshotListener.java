package com.automation.core.reporting;

import com.automation.core.config.ConfigData;
import com.automation.core.driver.DriverManager;
import com.automation.core.utils.LogUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

/**
 * Allure lifecycle listener (registered via {@code META-INF/services}) that attaches a
 * screenshot to every finished test, honouring {@code SCREENSHOT_PASS} / {@code SCREENSHOT_FAIL}.
 * <p>
 * This is the single place screenshots are attached to Allure, so failures are not attached twice.
 * </p>
 */
public class AllureScreenshotListener implements TestLifecycleListener {

    @Override
    public void beforeTestStop(TestResult result) {
        if (DriverManager.getDriver() == null || !shouldAttach(result.getStatus())) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
            String label = result.getName() + "_" + result.getStatus().value() + "_screenshot";
            Allure.addAttachment(label, "image/png", new ByteArrayInputStream(screenshot), "png");
        } catch (Exception e) {
            LogUtils.warn("Could not attach screenshot to Allure: " + e.getMessage());
        }
    }

    private static boolean shouldAttach(Status status) {
        if (status == Status.PASSED) return ConfigData.SCREENSHOT_PASS;
        if (status == Status.FAILED || status == Status.BROKEN) return ConfigData.SCREENSHOT_FAIL;
        return false;
    }
}
