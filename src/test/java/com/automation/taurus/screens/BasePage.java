package com.automation.taurus.screens;

import com.automation.core.driver.DriverManager;
import com.automation.core.ui.MobileUI;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

/**
 * Base class for all screen objects.
 * <p>
 * Screens hold locators, perform atomic UI actions and expose state queries.
 * They never assert — verification belongs to the test layer.
 * </p>
 */
public abstract class BasePage {

    protected BasePage() {
        PageFactory.initElements(new AppiumFieldDecorator(DriverManager.getDriver()), this);
    }

    // ═══════════════════════ SHARED LOCATORS (bottom navigation) ═══════════════════════

    @AndroidFindBy(accessibility = "Date")
    @iOSXCUITFindBy(accessibility = "Date")
    protected WebElement menuDate;

    @AndroidFindBy(accessibility = "Menu")
    @iOSXCUITFindBy(accessibility = "Menu")
    protected WebElement menuMenu;

    @AndroidFindBy(accessibility = "Wallet")
    @iOSXCUITFindBy(accessibility = "Wallet")
    protected WebElement menuWallet;

    @AndroidFindBy(accessibility = "Profile")
    @iOSXCUITFindBy(accessibility = "Profile")
    protected WebElement menuProfile;

    @AndroidFindBy(accessibility = "Config")
    @iOSXCUITFindBy(accessibility = "Config")
    protected WebElement menuConfig;

    @AndroidFindBy(accessibility = "Open navigation menu")
    @iOSXCUITFindBy(accessibility = "Open navigation menu")
    protected WebElement openNavigationLeftMenu;

    @AndroidFindBy(accessibility = "Web view")
    @iOSXCUITFindBy(accessibility = "Web view")
    protected WebElement itemWebView;

    @AndroidFindBy(accessibility = "Back")
    @iOSXCUITFindBy(accessibility = "Back")
    protected WebElement buttonBack;

    // ═══════════════════════ NAVIGATION ═══════════════════════

    @Step("Open Menu tab")
    public MenuPage openMenu() {
        MobileUI.clickElement(menuMenu);
        return new MenuPage();
    }

    @Step("Open Config tab")
    public ConfigPage openConfig() {
        MobileUI.clickElement(menuConfig);
        return new ConfigPage();
    }

    public void clickMenuDate() {
        MobileUI.clickElement(menuDate);
    }

    public void clickMenuWallet() {
        MobileUI.clickElement(menuWallet);
    }

    public void clickOpenNavigationLeftMenu() {
        MobileUI.clickElement(openNavigationLeftMenu);
    }

    public void clickItemWebView() {
        MobileUI.clickElement(itemWebView);
    }

    public void clickButtonBack() {
        MobileUI.clickElement(buttonBack);
    }

    // ═══════════════════════ STATE ═══════════════════════

    /** Waits for the bottom navigation, i.e. the user is logged in; {@code false} on timeout. */
    public boolean isBottomNavigationDisplayed() {
        return isVisibleWithinTimeout(menuMenu);
    }

    /** Waits up to the default explicit timeout for {@code element}; {@code false} instead of throwing. */
    protected static boolean isVisibleWithinTimeout(WebElement element) {
        try {
            MobileUI.waitForElementVisible(element);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
