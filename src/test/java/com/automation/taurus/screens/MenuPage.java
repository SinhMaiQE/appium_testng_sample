package com.automation.taurus.screens;

import com.automation.core.ui.MobileUI;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Screen object for the Menu (table list) screen.
 */
public class MenuPage extends BasePage {

    // ═══════════════════════ LOCATORS ═══════════════════════

    // TODO: iOS locators are not defined yet for this screen.
    @AndroidFindBy(xpath = "//android.widget.EditText")
    @iOSXCUITFindBy(accessibility = "")
    private WebElement inputSearch;

    @AndroidFindBy(xpath = "(//android.view.View[contains(@content-desc,\"Table\")])[1]")
    @iOSXCUITFindBy(accessibility = "")
    private WebElement firstItemTable;

    @AndroidFindBy(xpath = "//android.view.View[contains(@content-desc,\"Table\")]")
    @iOSXCUITFindBy(xpath = "")
    private List<WebElement> listItemTable;

    // ═══════════════════════ ACTIONS ═══════════════════════

    @Step("Search for table: {tableName}")
    public MenuPage searchTable(String tableName) {
        MobileUI.setText(inputSearch, tableName);
        return this;
    }

    @Step("Click first table item")
    public void clickFirstItemTable() {
        MobileUI.clickElement(firstItemTable);
    }

    // ═══════════════════════ STATE ═══════════════════════

    public int getTableCount() {
        return listItemTable.size();
    }
}
