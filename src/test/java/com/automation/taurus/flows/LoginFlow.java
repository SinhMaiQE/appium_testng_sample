package com.automation.taurus.flows;

import com.automation.taurus.data.UserCredentials;
import com.automation.taurus.screens.LoginPage;
import com.automation.taurus.screens.MenuPage;
import io.qameta.allure.Step;

/**
 * Business flow (use case) for authentication.
 * <p>
 * Flows compose screen actions into user-level operations so tests read as scenarios
 * and screens stay reusable.
 * </p>
 */
public final class LoginFlow {

    private LoginFlow() {
        // Utility class — prevent instantiation
    }

    /** Submits the login form with the given credentials and stays on whatever screen results. */
    @Step("Submit login as {credentials.username}")
    public static LoginPage submitLogin(UserCredentials credentials) {
        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername(credentials.username())
                .enterPassword(credentials.password())
                .tapSignIn();
        return loginPage;
    }

    /**
     * Logs in and fails fast if the home screen is not reached — use it as a precondition
     * for tests whose subject is not the login itself.
     */
    @Step("Log in as {credentials.username}")
    public static MenuPage loginAs(UserCredentials credentials) {
        LoginPage loginPage = submitLogin(credentials);
        if (!loginPage.isBottomNavigationDisplayed()) {
            throw new IllegalStateException("Precondition failed: could not log in as " + credentials.username());
        }
        return new MenuPage();
    }
}
