package com.automation.core.driver;

import com.automation.core.utils.LogUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

import static com.automation.core.driver.DeviceOptions.isBlank;

/**
 * Creates {@link AppiumDriver} sessions from {@link DeviceOptions}.
 * <p>
 * Knows nothing about TestNG or the application under test — it only translates
 * device options into Appium capabilities.
 * </p>
 */
public final class DriverFactory {

    private DriverFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Creates a new driver session for the given device.
     *
     * @throws DriverInitializationException if the session cannot be created
     */
    public static AppiumDriver create(DeviceOptions options) {
        LogUtils.info("Creating " + options.platform() + " driver on " + options.deviceName()
                + " via " + options.serverUrl() + " (thread " + Thread.currentThread().threadId() + ")");
        try {
            URL serverUrl = URI.create(options.serverUrl()).toURL();
            return switch (options.platform()) {
                case ANDROID -> new AndroidDriver(serverUrl, androidOptions(options));
                case IOS -> new IOSDriver(serverUrl, iosOptions(options));
            };
        } catch (MalformedURLException | RuntimeException e) {
            throw new DriverInitializationException(
                    "Failed to initialize Appium driver on device " + options.deviceName(), e);
        }
    }

    private static UiAutomator2Options androidOptions(DeviceOptions o) {
        UiAutomator2Options caps = new UiAutomator2Options()
                .setPlatformName(o.platform().name())
                .setPlatformVersion(o.platformVersion())
                .setDeviceName(o.deviceName())
                .setAutomationName(o.automationNameOrDefault())
                .setNoReset(o.noReset());
        if (!isBlank(o.udid())) caps.setUdid(o.udid());
        if (!isBlank(o.appPackage())) caps.setAppPackage(o.appPackage());
        if (!isBlank(o.appActivity())) caps.setAppActivity(o.appActivity());
        if (o.systemPort() != null) caps.setSystemPort(o.systemPort());
        return caps;
    }

    private static XCUITestOptions iosOptions(DeviceOptions o) {
        XCUITestOptions caps = new XCUITestOptions()
                .setPlatformName(o.platform().name())
                .setPlatformVersion(o.platformVersion())
                .setDeviceName(o.deviceName())
                .setAutomationName(o.automationNameOrDefault())
                .setNoReset(o.noReset());
        if (!isBlank(o.udid())) caps.setUdid(o.udid());
        return caps;
    }

    /** Thrown when an Appium session cannot be created. */
    public static class DriverInitializationException extends RuntimeException {
        public DriverInitializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
