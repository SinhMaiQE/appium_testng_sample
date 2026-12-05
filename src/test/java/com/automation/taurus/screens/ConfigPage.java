package com.automation.taurus.screens;

import com.automation.core.ui.MobileUI;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Screen object for the Config tab and its "Server database" sub-screen.
 * <p>
 * Replaces the locators that used to be hard-coded in {@code BaseTest.downloadDataFromServer}.
 * </p>
 */
public class ConfigPage extends BasePage {

    private static final int DOWNLOAD_TIMEOUT_SECONDS = 30;

    // TODO: iOS locators are not defined yet for this screen.
    @AndroidFindBy(accessibility = "Server database")
    @iOSXCUITFindBy(accessibility = "Server database")
    private WebElement itemServerDatabase;

    @AndroidFindBy(accessibility = "Replace")
    @iOSXCUITFindBy(accessibility = "Replace")
    private WebElement buttonReplace;

    private static final By DOWNLOADED_LABEL = AppiumBy.accessibilityId("Downloaded");

    private static By downloadButtonOf(int dataSet) {
        return AppiumBy.xpath("//android.view.View[contains(@content-desc,'Data " + dataSet
                + "')]/android.widget.Button");
    }

    // ═══════════════════════ ACTIONS ═══════════════════════

    @Step("Open Server database")
    public ConfigPage openServerDatabase() {
        MobileUI.clickElement(itemServerDatabase);
        return this;
    }

    @Step("Download demo data set {dataSet} (replace existing)")
    public ConfigPage downloadDataSet(int dataSet) {
        MobileUI.clickElement(downloadButtonOf(dataSet));
        MobileUI.clickElement(buttonReplace);
        return this;
    }

    // ═══════════════════════ STATE ═══════════════════════

    /** Waits for the "Downloaded" confirmation; returns {@code false} if it never appears. */
    public boolean waitForDownloadCompleted() {
        try {
            MobileUI.waitForElementVisible(DOWNLOADED_LABEL, DOWNLOAD_TIMEOUT_SECONDS);
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
