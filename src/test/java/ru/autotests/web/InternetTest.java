package ru.autotests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.autotests.web.pages.InternetPages;
import ru.autotests.reporting.ReportSteps;

public class InternetTest {
    private WebDriver driver;
    private InternetPages pages;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000");
        driver = new ChromeDriver(options);
        pages = new InternetPages(driver);
        pages.open(System.getProperty("web.url", "https://the-internet.herokuapp.com/"));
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
    public void homeAndNavigation() {
        Assert.assertEquals(pages.homeHeading(), "Welcome to the-internet");
        pages.navigate("Checkboxes");
        Assert.assertEquals(pages.heading(), "Checkboxes");
    }

    @Test
    public void filterExamples() {
        pages.filter("checkbox");
        Assert.assertTrue(pages.linkVisible("Checkboxes"));
        Assert.assertFalse(pages.linkVisible("Dropdown"));
    }

    @Test
    public void changeCheckbox() {
        pages.navigate("Checkboxes");
        boolean initial = pages.firstCheckboxSelected();
        pages.toggleFirstCheckbox();
        Assert.assertNotEquals(pages.firstCheckboxSelected(), initial);
        pages.toggleFirstCheckbox();
        Assert.assertEquals(pages.firstCheckboxSelected(), initial);
    }

    @Test
    public void selectDropdownOption() {
        pages.navigate("Dropdown");
        pages.selectOption("Option 2");
        Assert.assertEquals(pages.selectedOption(), "Option 2");
    }

    @Test
    public void addAndRemoveElement() {
        pages.navigate("Add/Remove Elements");
        pages.addElement();
        Assert.assertEquals(pages.deleteButtons(), 1);
        pages.deleteElement();
        Assert.assertEquals(pages.deleteButtons(), 0);
    }

    @Test
    public void waitForDynamicContent() {
        pages.navigate("Dynamic Loading");
        pages.navigate("Example 1: Element on page that is hidden");
        pages.startLoading();
        Assert.assertEquals(pages.loadedText(), "Hello World!");
    }
}
