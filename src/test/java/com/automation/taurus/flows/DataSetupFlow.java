package com.automation.taurus.flows;

import com.automation.core.utils.LogUtils;
import com.automation.taurus.screens.BasePage;
import com.automation.taurus.screens.ConfigPage;
import io.qameta.allure.Step;

/**
 * Business flow for preparing application data through the in-app "Server database" screen.
 */
public final class DataSetupFlow {

    private DataSetupFlow() {
        // Utility class — prevent instantiation
    }

    /**
     * Downloads a demo data set (1–5) and returns to the previous screen.
     *
     * @throws IllegalStateException if the download is not confirmed
     */
    @Step("Download demo data set {dataSet} from server")
    public static void downloadDemoData(BasePage from, int dataSet) {
        ConfigPage configPage = from.openConfig()
                .openServerDatabase()
                .downloadDataSet(dataSet);

        if (!configPage.waitForDownloadCompleted()) {
            throw new IllegalStateException("Precondition failed: demo data " + dataSet + " was not downloaded");
        }
        LogUtils.info("Demo data " + dataSet + " downloaded successfully");
        configPage.clickButtonBack();
    }
}
