package com.automation.taurus.tests;

import com.automation.taurus.base.BaseTest;
import com.automation.taurus.data.TestData;
import com.automation.taurus.flows.LoginFlow;
import com.automation.taurus.screens.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Test cases for the Login screen.
 *
 * <p>Run: {@code mvn test -Dsuite=SuiteLoginTest}</p>
 */
@Epic("Mobile App")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "TC01 — Login with invalid credentials should show error")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginFailWithInvalidCredentials() {
        LoginPage loginPage = LoginFlow.submitLogin(TestData.invalidUser());

        assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed after failed login");
        assertEquals(loginPage.getErrorMessage(), LoginPage.INVALID_CREDENTIALS_MESSAGE,
                "Error message text does not match expected value");
    }

    @Test(description = "TC02 — Login with valid credentials should navigate to Menu")
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    public void testLoginSuccess() {
        LoginPage loginPage = LoginFlow.submitLogin(TestData.validUser());

        assertTrue(loginPage.isBottomNavigationDisplayed(), "Menu not found after login");
    }
}
