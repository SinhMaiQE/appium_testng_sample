package com.automation.taurus.base;

import com.automation.core.config.ConfigData;
import com.automation.core.driver.AppiumServerManager;
import com.automation.core.driver.DeviceOptions;
import com.automation.core.driver.DriverFactory;
import com.automation.core.driver.DriverManager;
import com.automation.core.driver.Platform;
import com.automation.core.utils.FileCleanupHelper;
import com.automation.core.utils.LogUtils;
import com.automation.taurus.listeners.TestListener;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Base class for all test classes.
 * <p>
 * Only wires TestNG lifecycle hooks to the core layer: suite parameters are mapped to
 * {@link DeviceOptions}, then {@link AppiumServerManager} / {@link DriverFactory} do the work.
 * It contains no locators and no business steps — those live in screens and flows.
 * </p>
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void cleanOutputFolders() {
        FileCleanupHelper.deleteOutputFiles();
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platformName", "platformVersion", "deviceName", "udid", "automationName",
            "appPackage", "appActivity", "noReset", "host", "port", "systemPort"})
    public void setUpDriver(
            String platformName,
            String platformVersion,
            String deviceName,
            @Optional String udid,
            @Optional String automationName,
            @Optional String appPackage,
            @Optional String appActivity,
            @Optional("false") boolean noReset,
            @Optional("127.0.0.1") String host,
            @Optional("4723") String port,
            @Optional String systemPort) {

        DeviceOptions options = new DeviceOptions(
                Platform.from(platformName), platformVersion, deviceName, udid, automationName,
                appPackage, appActivity, noReset, host, Integer.parseInt(port.trim()),
                systemPort == null || systemPort.isBlank() ? null : Integer.parseInt(systemPort.trim()));

        if (ConfigData.APPIUM_DRIVER_LOCAL_SERVICE) {
            AppiumServerManager.start(options.host(), options.port());
        }
        DriverManager.setDriver(DriverFactory.create(options));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        try {
            DriverManager.quitDriver();
            LogUtils.info("Driver quit for thread: " + Thread.currentThread().threadId());
        } finally {
            if (ConfigData.APPIUM_DRIVER_LOCAL_SERVICE) {
                AppiumServerManager.stop();
            }
        }
    }
}
