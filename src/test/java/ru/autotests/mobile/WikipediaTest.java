package ru.autotests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.autotests.mobile.pages.WikipediaScreen;
import ru.autotests.reporting.ReportSteps;

public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaScreen screen;

    @BeforeMethod
    public void setUp() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(System.getProperty("device.name", "Android Emulator"))
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAutomationName("UiAutomator2")
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));
        String udid = System.getProperty("device.udid", "");
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        driver = new AndroidDriver(new URL(System.getProperty("appium.url", "http://127.0.0.1:4723")), options);
        screen = new WikipediaScreen(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            if (!result.isSuccess()) {
                ReportSteps.screenshot(driver, "Экран при ошибке");
            }
            driver.quit();
        }
    }

    @Test
    public void mainScreenShowsNavigation() {
        Assert.assertTrue(screen.homeVisible());
    }

    @Test
    public void searchShowsRelevantResult() {
        screen.openSearch();
        screen.search("Albert Einstein");
        Assert.assertTrue(screen.resultVisible("Albert Einstein"));
    }

    @DataProvider
    public Object[][] articles() {
        return new Object[][] {{"Albert Einstein"}, {"Solar System"}};
    }

    @Test(dataProvider = "articles")
    public void openArticleAndCheckTitle(String title) {
        screen.openSearch();
        screen.search(title);
        screen.openResult(title);
        Assert.assertEquals(screen.articleTitle(title), title);
    }
}
