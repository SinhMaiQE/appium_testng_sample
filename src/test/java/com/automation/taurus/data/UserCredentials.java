package com.automation.taurus.data;

/**
 * Login credentials used by tests.
 */
public record UserCredentials(String username, String password) {

    /** Masks the password so it never ends up in logs or Allure step names. */
    @Override
    public String toString() {
        return "UserCredentials[username=" + username + ", password=***]";
    }
}
