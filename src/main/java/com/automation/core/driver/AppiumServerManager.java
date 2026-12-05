package com.automation.core.driver;

import com.automation.core.config.ConfigData;
import com.automation.core.utils.LogUtils;
import com.automation.core.utils.SystemHelpers;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.time.Duration;

/**
 * Starts and stops a local Appium server per thread, so parallel tests never share a server.
 */
public final class AppiumServerManager {

    private static final ThreadLocal<AppiumDriverLocalService> SERVICE = new ThreadLocal<>();

    private AppiumServerManager() {
        // Utility class — prevent instantiation
    }

    /** Kills anything on {@code port} and starts a fresh Appium server for the current thread. */
    public static void start(String host, int port) {
        LogUtils.info("Starting Appium server on " + host + ":" + port);
        SystemHelpers.killProcessOnPort(String.valueOf(port));

        AppiumDriverLocalService service = AppiumDriverLocalService.buildService(new AppiumServiceBuilder()
                .withIPAddress(host)
                .usingPort(port)
                .withArgument(GeneralServerFlag.LOG_LEVEL, "info")
                .withTimeout(Duration.ofSeconds(ConfigData.TIMEOUT_SERVICE)));
        service.start();
        SERVICE.set(service);

        if (!service.isRunning()) {
            throw new IllegalStateException("Failed to start Appium server on " + host + ":" + port);
        }
        LogUtils.info("Appium server started on " + service.getUrl());
    }

    /** Stops the current thread's server, if any. Safe to call when none was started. */
    public static void stop() {
        AppiumDriverLocalService service = SERVICE.get();
        try {
            if (service != null && service.isRunning()) {
                service.stop();
                LogUtils.info("Appium server stopped: " + service.getUrl());
            }
        } finally {
            SERVICE.remove();
        }
    }
}
