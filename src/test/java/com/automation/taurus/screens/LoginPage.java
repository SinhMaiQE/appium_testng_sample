package com.automation.taurus.screens;

import com.automation.core.ui.MobileUI;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/**
 * Screen object for the Login screen.
 */
public class LoginPage extends BasePage {

    public static final String INVALID_CREDENTIALS_MESSAGE = " Invalid email or password";

    // ═══════════════════════ LOCATORS ═══════════════════════

    @AndroidFindBy(xpath = "//android.view.View[@content-desc=\"Mobile App Flutter Beta\"]"
            + "/following-sibling::android.widget.EditText[1]")
    @iOSXCUITFindBy(accessibility = "username")
    private WebElement usernameField;

    @AndroidFindBy(xpath = "//android.view.View[@content-desc=\"Mobile App Flutter Beta\"]"
            + "/following-sibling::android.widget.EditText[2]")
    @iOSXCUITFindBy(accessibility = "password")
    private WebElement passwordField;

    @AndroidFindBy(xpath = "//android.widget.Button[@content-desc=\"Sign in\"]")
    @iOSXCUITFindBy(id = "loginBtn")
    private WebElement loginButton;

    @AndroidFindBy(accessibility = INVALID_CREDENTIALS_MESSAGE)
    @iOSXCUITFindBy(accessibility = INVALID_CREDENTIALS_MESSAGE)
    private WebElement errorMessage;

    // ═══════════════════════ ACTIONS ═══════════════════════

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        MobileUI.setText(usernameField, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        MobileUI.setText(passwordField, password);
        return this;
    }

    @Step("Tap Sign in")
    public void tapSignIn() {
        MobileUI.clickElement(loginButton);
    }

    // ═══════════════════════ STATE ═══════════════════════

    public boolean isErrorMessageDisplayed() {
        return isVisibleWithinTimeout(errorMessage);
    }

    public String getErrorMessage() {
        return MobileUI.getElementAttribute(errorMessage, "content-desc");
    }
}
