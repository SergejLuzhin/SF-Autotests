package ru.autotests.web.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.autotests.reporting.ReportSteps;

public class InternetPages {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public InternetPages(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String url) {
        ReportSteps.step(driver, "Открыть сайт " + url, () -> {
            driver.get(url);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h1.heading")));
        });
    }

    public String homeHeading() {
        return ReportSteps.step(driver, "Прочитать заголовок главной страницы",
                () -> driver.findElement(By.cssSelector("h1.heading")).getText());
    }

    public void navigate(String name) {
        ReportSteps.step(driver, "Перейти в раздел " + name,
                () -> wait.until(ExpectedConditions.elementToBeClickable(By.linkText(name))).click());
    }

    public String heading() {
        return ReportSteps.step(driver, "Прочитать заголовок раздела",
                () -> wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content h3"))).getText());
    }

    public void filter(String query) {
        ReportSteps.step(driver, "Отфильтровать каталог: " + query,
                () -> driver.findElement(By.id("example-filter")).sendKeys(query));
    }

    public boolean linkVisible(String name) {
        return ReportSteps.step(driver, "Проверить видимость ссылки " + name,
                () -> driver.findElements(By.xpath("//a[normalize-space(.)='" + name + "']")).stream()
                        .anyMatch(WebElement::isDisplayed));
    }

    public void toggleFirstCheckbox() {
        ReportSteps.step(driver, "Переключить первый чекбокс",
                () -> driver.findElements(By.cssSelector("#checkboxes input")).get(0).click());
    }

    public boolean firstCheckboxSelected() {
        return ReportSteps.step(driver, "Прочитать состояние чекбокса",
                () -> driver.findElements(By.cssSelector("#checkboxes input")).get(0).isSelected());
    }

    public void selectOption(String label) {
        ReportSteps.step(driver, "Выбрать пункт " + label,
                () -> new Select(driver.findElement(By.id("dropdown"))).selectByVisibleText(label));
    }

    public String selectedOption() {
        return ReportSteps.step(driver, "Прочитать выбранный пункт",
                () -> new Select(driver.findElement(By.id("dropdown"))).getFirstSelectedOption().getText());
    }

    public void addElement() {
        ReportSteps.step(driver, "Добавить элемент",
                () -> driver.findElement(By.cssSelector("button[onclick='addElement()']")).click());
    }

    public int deleteButtons() {
        return ReportSteps.step(driver, "Подсчитать кнопки удаления",
                () -> driver.findElements(By.cssSelector("#elements .added-manually")).size());
    }

    public void deleteElement() {
        ReportSteps.step(driver, "Удалить элемент", () -> {
            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#elements .added-manually")));
            button.click();
            wait.until(ExpectedConditions.stalenessOf(button));
        });
    }

    public void startLoading() {
        ReportSteps.step(driver, "Начать динамическую загрузку",
                () -> driver.findElement(By.cssSelector("#start button")).click());
    }

    public String loadedText() {
        return ReportSteps.step(driver, "Дождаться загруженного текста",
                () -> wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#finish h4"))).getText());
    }
}
