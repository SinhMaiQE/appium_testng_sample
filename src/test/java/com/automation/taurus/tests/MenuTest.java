package com.automation.taurus.tests;

import com.automation.taurus.base.BaseTest;
import com.automation.taurus.data.TestData;
import com.automation.taurus.flows.DataSetupFlow;
import com.automation.taurus.flows.LoginFlow;
import com.automation.taurus.screens.MenuPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/**
 * Test cases for the Menu (table list) screen.
 *
 * <p>Run: {@code mvn test -Dsuite=SuiteMenuPage}</p>
 */
@Epic("Mobile App")
@Feature("Menu — Table Search")
public class MenuTest extends BaseTest {

    @Test(description = "TC01 — Search for a table should return at least the expected number of results")
    @Story("Table Search")
    @Severity(SeverityLevel.NORMAL)
    public void testSearchTable() {
        // Arrange
        MenuPage home = LoginFlow.loginAs(TestData.validUser());
        DataSetupFlow.downloadDemoData(home, TestData.serverDataSet());

        // Act
        int expectedMinimum = TestData.searchMinimumResults();
        int actual = home.openMenu()
                .searchTable(TestData.searchTableName())
                .getTableCount();

        // Assert
        assertTrue(actual >= expectedMinimum,
                "Expected at least " + expectedMinimum + " tables but found " + actual);
    }
}
