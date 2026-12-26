package ru.autotests.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.autotests.reporting.ReportSteps;

public class WikipediaScreen {
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
    }

    private By id(String name) {
        return By.id("org.wikipedia:id/" + name);
    }

    public boolean homeVisible() {
        return ReportSteps.step(driver, "Проверить навигацию главного экрана",
                () -> wait.until(ExpectedConditions.visibilityOfElementLocated(id("main_nav_bar"))).isDisplayed());
    }

    public void openSearch() {
        ReportSteps.step(driver, "Открыть вкладку поиска", () -> wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']"))).click());
        if (!driver.findElements(id("touch_outside")).isEmpty()) {
            ReportSteps.step(driver, "Закрыть подсказку виджета",
                    () -> driver.findElement(id("touch_outside")).click());
        }
        ReportSteps.step(driver, "Открыть строку поиска", () -> {
            wait.until(ExpectedConditions.elementToBeClickable(id("search_card"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(id("search_src_text")));
        });
    }

    public void search(String query) {
        ReportSteps.step(driver, "Ввести запрос " + query, () -> {
            WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(id("search_src_text")));
            input.clear();
            input.sendKeys(query);
        });
    }

    public boolean resultVisible(String title) {
        return ReportSteps.step(driver, "Проверить результат " + title,
                () -> wait.until(ExpectedConditions.visibilityOfElementLocated(result(title))).isDisplayed());
    }

    public void openResult(String title) {
        ReportSteps.step(driver, "Открыть статью " + title, () -> {
            wait.until(ExpectedConditions.elementToBeClickable(result(title))).click();
            wait.until(d -> !d.findElements(id("page_actions_tab_layout")).isEmpty()
                    || !d.findElements(AppiumBy.accessibilityId("Close")).isEmpty());
        });
        if (!driver.findElements(AppiumBy.accessibilityId("Close")).isEmpty()) {
            ReportSteps.step(driver, "Закрыть информационный экран",
                    () -> driver.findElement(AppiumBy.accessibilityId("Close")).click());
        }
    }

    public String articleTitle(String title) {
        return ReportSteps.step(driver, "Прочитать заголовок статьи " + title,
                () -> wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//android.webkit.WebView[@text='" + title + "']"))).getText());
    }

    private By result(String title) {
        return By.xpath("//*[@resource-id='org.wikipedia:id/fragment_search_results']//*[@text='" + title + "']");
    }
}
