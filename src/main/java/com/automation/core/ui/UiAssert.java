package com.automation.core.ui;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

/**
 * UI assertions built on top of {@link MobileUI} state queries.
 * <p>
 * Kept separate from {@link MobileUI} so that screen objects only perform actions and expose
 * state, while tests decide what to verify.
 * </p>
 */
public final class UiAssert {

    private UiAssert() {
        // Utility class — prevent instantiation
    }

    @Step("Verify element is displayed")
    public static void verifyElementPresentAndDisplayed(WebElement element, String message) {
        Assert.assertTrue(MobileUI.isElementPresentAndDisplayed(element), message);
    }

    @Step("Verify element {0} is displayed")
    public static void verifyElementPresentAndDisplayed(By locator, String message) {
        Assert.assertTrue(MobileUI.isElementPresentAndDisplayed(locator), message);
    }

    public static void verifyElementEnabled(WebElement element, String message) {
        Assert.assertTrue(MobileUI.isElementEnabled(element), message);
    }

    public static void verifyElementEnabled(By locator, String message) {
        Assert.assertTrue(MobileUI.isElementEnabled(locator), message);
    }

    public static void verifyElementSelected(WebElement element, String message) {
        Assert.assertTrue(MobileUI.isElementSelected(element), message);
    }

    public static void verifyElementSelected(By locator, String message) {
        Assert.assertTrue(MobileUI.isElementSelected(locator), message);
    }

    public static void verifyElementText(WebElement element, String expected, String message) {
        Assert.assertEquals(MobileUI.getElementText(element), expected, message);
    }

    public static void verifyElementText(By locator, String expected, String message) {
        Assert.assertEquals(MobileUI.getElementText(locator), expected, message);
    }

    public static void verifyElementAttribute(WebElement element, String attribute,
                                              String expected, String message) {
        Assert.assertEquals(MobileUI.getElementAttribute(element, attribute), expected, message);
    }

    public static void verifyElementAttribute(By locator, String attribute,
                                              String expected, String message) {
        Assert.assertEquals(MobileUI.getElementAttribute(locator, attribute), expected, message);
    }
}
