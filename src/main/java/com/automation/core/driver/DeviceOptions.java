package com.automation.core.driver;

/**
 * Immutable description of the device / Appium endpoint a session should be created on.
 * <p>
 * Optional values may be {@code null} or blank; {@link DriverFactory} only applies the
 * capabilities that are actually set.
 * </p>
 *
 * @param platform        target platform
 * @param platformVersion OS version (e.g. {@code "16"})
 * @param deviceName      device name capability
 * @param udid            optional device UDID
 * @param automationName  optional automation name; falls back to the platform default
 * @param appPackage      optional Android app package
 * @param appActivity     optional Android launch activity
 * @param noReset         whether to keep app state between sessions
 * @param host            Appium server host
 * @param port            Appium server port
 * @param systemPort      optional UiAutomator2 system port (needed for parallel Android runs)
 */
public record DeviceOptions(
        Platform platform,
        String platformVersion,
        String deviceName,
        String udid,
        String automationName,
        String appPackage,
        String appActivity,
        boolean noReset,
        String host,
        int port,
        Integer systemPort) {

    public DeviceOptions {
        if (platform == null) throw new IllegalArgumentException("platform must not be null");
        if (host == null || host.isBlank()) throw new IllegalArgumentException("host must not be blank");
    }

    /** Appium server URL, e.g. {@code http://127.0.0.1:4723}. */
    public String serverUrl() {
        return "http://" + host + ":" + port;
    }

    public String automationNameOrDefault() {
        return isBlank(automationName) ? platform.defaultAutomationName() : automationName;
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
