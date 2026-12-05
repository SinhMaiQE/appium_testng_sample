package com.automation.core.driver;

import java.util.Locale;

/**
 * Mobile platforms supported by the framework.
 */
public enum Platform {

    ANDROID("UiAutomator2"),
    IOS("XCUITest");

    private final String defaultAutomationName;

    Platform(String defaultAutomationName) {
        this.defaultAutomationName = defaultAutomationName;
    }

    public String defaultAutomationName() {
        return defaultAutomationName;
    }

    /**
     * Parses a platform name case-insensitively (e.g. {@code "Android"}, {@code "ios"}).
     *
     * @throws IllegalArgumentException if the value is blank or not supported
     */
    public static Platform from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("platformName must not be blank");
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported platform: " + value, e);
        }
    }
}
