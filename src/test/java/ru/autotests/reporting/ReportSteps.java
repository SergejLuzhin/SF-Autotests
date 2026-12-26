package ru.autotests.reporting;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.util.function.Supplier;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

public final class ReportSteps {
    private ReportSteps() {
    }

    public static void screenshot(WebDriver driver, String name) {
        if (driver == null) {
            return;
        }
        try {
            byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(image), ".png");
        } catch (WebDriverException e) {
            Allure.addAttachment("Скриншот недоступен", e.toString());
        }
    }

    public static void step(WebDriver driver, String name, Runnable action) {
        Allure.step(name, () -> {
            try {
                action.run();
            } finally {
                screenshot(driver, "Экран после шага");
            }
        });
    }

    public static <T> T step(WebDriver driver, String name, Supplier<T> action) {
        return Allure.step(name, () -> {
            try {
                return action.get();
            } finally {
                screenshot(driver, "Экран после шага");
            }
        });
    }
}
