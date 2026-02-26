package org.example.alchemy;

import org.example.utils.DriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.alchemy.AlchemyLocators.ALCHEMY_ICON;
import static org.example.alchemy.AlchemyLocators.GET_HINTS_BUTTON;
import static org.example.alchemy.AlchemyLocators.HINTS_BUTTON;
import static org.example.alchemy.AlchemyLocators.HINTS_COUNTER;
import static org.example.alchemy.AlchemyLocators.PLAY_BUTTON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class AlchemyTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    @BeforeEach
    public void setUp() {
        DriverManager.initDriver();
    }

    @AfterEach
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test
    public void testHintsIncrease() {
        var driver = DriverManager.getDriver();
        var wait = new WebDriverWait(driver, TIMEOUT);

        try {
            System.out.println("[INFO] Поиск иконки Alchemy на рабочем столе...");
            clickWhenReady(wait, ALCHEMY_ICON, "Alchemy icon");

            safeSleep(2000);
            clickWhenReady(wait, PLAY_BUTTON, "Play button");

            clickWhenReady(wait, HINTS_BUTTON, "Hints button (lamp)");

            int initialHints = extractHintsCount(wait);
            System.out.println("[INFO] Начальное количество подсказок: " + initialHints);

            clickWhenReady(wait, GET_HINTS_BUTTON, "Get hints button");

            System.out.println("[INFO] Имитация просмотра рекламы (5 секунд)...");
            safeSleep(5000);

            int newHints = extractHintsCount(wait);
            System.out.println("[INFO] Новое количество подсказок: " + newHints);

            assertEquals(4, newHints, "[ERROR] Количество подсказок не равно 4");

            System.out.println("[INFO] Выход из приложения (3 раза Back)");
            for (int i = 0; i < 3; i++) {
                driver.navigate().back();
                System.out.println("[ACTION] Back " + (i + 1));
                safeSleep(1000);
            }

            System.out.println("[PASS] Тест пройден! Подсказок: " + newHints);

        } catch (Exception e) {
            System.err.println("[ERROR] Ошибка в тесте: " + e.getMessage());
            e.printStackTrace();
            fail("[FAIL] Тест провален: " + e.getMessage());
        }
    }

    private int extractHintsCount(WebDriverWait wait) {
        try {
            WebElement counter = wait.until(ExpectedConditions.presenceOfElementLocated(HINTS_COUNTER));
            String text = counter.getText();
            System.out.println("[INFO] Текст счетчика: " + text);

            Pattern pattern = Pattern.compile("\\((\\d+)\\)");
            Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
            return 0;
        } catch (Exception e) {
            System.out.println("[WARN] Не удалось получить количество подсказок: " + e.getMessage());
            return 0;
        }
    }

    private void safeSleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void clickWhenReady(WebDriverWait wait, By locator, String elementName) {
        try {
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            safeSleep(1000);
            element.click();
            System.out.println("[ACTION] Нажатие на элемент: " + elementName);
        } catch (Exception e) {
            System.err.println("[ERROR] Не удалось нажать на " + elementName + ": " + e.getMessage());
            throw e;
        }
    }
}