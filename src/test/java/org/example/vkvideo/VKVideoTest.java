package org.example.vkvideo;

import org.example.utils.DriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.example.vkvideo.VKVideoLocators.FIRST_VIDEO;
import static org.example.vkvideo.VKVideoLocators.MAIN_CONTAINER;
import static org.example.vkvideo.VKVideoLocators.SKIP_BUTTON;
import static org.example.vkvideo.VKVideoLocators.VIDEO_PLAYER;
import static org.example.vkvideo.VKVideoLocators.VIDEO_TIME;
import static org.example.vkvideo.VKVideoLocators.VK_ICON;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class VKVideoTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final Duration SHORT_TIMEOUT = Duration.ofSeconds(3);

    @BeforeEach
    public void setUp() {
        DriverManager.initDriver();
    }

    @AfterEach
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test
    public void testVideoPlayback() {
        var driver = DriverManager.getDriver();
        var wait = new WebDriverWait(driver, TIMEOUT);

        try {
            handleVkIconIfNeeded(wait);

            if (isElementPresent(wait, SKIP_BUTTON, SHORT_TIMEOUT)) {
                clickWhenReady(wait, SKIP_BUTTON, "Skip button");
            } else {
                System.out.println("[INFO] Кнопка пропуска не найдена, пропускаем шаг");
            }

            wait.until(ExpectedConditions.presenceOfElementLocated(MAIN_CONTAINER));
            System.out.println("[INFO] Главный экран загружен");

            clickWhenReady(wait, FIRST_VIDEO, "First video");
            System.out.println("[INFO] Первое видео нажато");

            safeSleep(2000);

            tapOnVideoToShowControls(wait);

            WebElement timeElement = wait.until(ExpectedConditions.presenceOfElementLocated(VIDEO_TIME));
            System.out.println("[INFO] Найден элемент времени: " + timeElement.getText());

            boolean isPlaying = checkVideoProgress(wait);

            assertTrue(isPlaying, "[ERROR] Видео не воспроизводится");
            System.out.println("[PASS] Тест пройден, Видео играет");

        } catch (Exception e) {
            System.err.println("[ERROR] Ошибка в тесте: " + e.getMessage());
            e.printStackTrace();
            fail("[FAIL] Тест провален: " + e.getMessage());
        }
    }

    private boolean isElementPresent(WebDriverWait wait, By locator, Duration timeout) {
        try {
            WebDriverWait shortWait = new WebDriverWait(DriverManager.getDriver(), timeout);
            shortWait.until(ExpectedConditions.presenceOfElementLocated(locator));
            System.out.println("[INFO] Элемент найден: " + locator);
            return true;
        } catch (Exception e) {
            System.out.println("[INFO] Элемент не найден (это нормально): " + locator);
            return false;
        }
    }

    private void clickWhenReady(WebDriverWait wait, By locator, String elementName) {
        int maxAttempts = 3;
        int attempt = 0;

        while (attempt < maxAttempts) {
            try {
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
                element.click();
                System.out.println("[ACTION] Нажатие на элемент: " + elementName);
                return;
            } catch (StaleElementReferenceException e) {
                attempt++;
                System.out.println("[WARN] StaleElementReferenceException при клике на " + elementName
                                   + ", попытка " + attempt + " из " + maxAttempts);
                if (attempt == maxAttempts) {
                    System.err.println("[ERROR] Не удалось нажать на " + elementName + " после " + maxAttempts + " попыток");
                    throw e;
                }
                safeSleep(500);
            } catch (Exception e) {
                System.err.println("[ERROR] Не удалось нажать на " + elementName + ": " + e.getMessage());
                throw e;
            }
        }
    }

    private void safeSleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[ERROR] Прерывание потока: " + e.getMessage());
        }
    }

    private void tapOnVideoToShowControls(WebDriverWait wait) {
        try {
            WebElement videoPlayer = wait.until(ExpectedConditions.presenceOfElementLocated(VIDEO_PLAYER));
            videoPlayer.click();
            System.out.println("[ACTION] Click по видео (video_subtitles) для отображения элементов управления");
            safeSleep(1000);
        } catch (Exception e) {
            System.out.println("[WARN] Не удалось тапнуть по видео: " + e.getMessage());
        }
    }

    private void handleVkIconIfNeeded(WebDriverWait wait) {
        try {
            WebElement vkIcon = wait.until(ExpectedConditions.elementToBeClickable(VK_ICON));
            vkIcon.click();
            System.out.println("[INFO] VK Video иконка нажата");
        } catch (Exception e) {
            System.out.println("[INFO] Иконка VK Video не найдена, возможно приложение уже открыто");
        }
    }

    private boolean checkVideoProgress(WebDriverWait wait) {
        var driver = DriverManager.getDriver();

        try {
            WebElement timeElement = driver.findElement(VIDEO_TIME);
            String initialTimeText = timeElement.getText();
            String initialCurrentTime = parseCurrentTime(initialTimeText);
            System.out.println("[INFO] Начальное время: " + initialCurrentTime);

            System.out.println("[INFO] Ожидание 3 секунды...");
            safeSleep(3000);

            tapOnVideoToShowControls(wait);

            WebElement updatedTimeElement = driver.findElement(VIDEO_TIME);
            String newTimeText = updatedTimeElement.getText();
            String newCurrentTime = parseCurrentTime(newTimeText);
            System.out.println("[INFO] Новое время: " + newCurrentTime);

            boolean timeIncreased = compareTimes(newCurrentTime, initialCurrentTime) > 0;

            if (timeIncreased) {
                System.out.println("[INFO] Время увеличилось с " + initialCurrentTime + " до " + newCurrentTime);
                return true;
            } else {
                System.out.println("[WARN] Время не изменилось: " + initialCurrentTime + " -> " + newCurrentTime);
                return false;
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Ошибка при проверке прогресса видео: " + e.getMessage());
            return false;
        }
    }

    private String parseCurrentTime(String timeText) {
        if (timeText == null || timeText.isEmpty()) {
            return "0:00";
        }

        String[] parts = timeText.split("/");
        if (parts.length > 0) {
            return parts[0].trim();
        }
        return "0:00";
    }

    private int compareTimes(String time1, String time2) {
        return convertTimeToSeconds(time1) - convertTimeToSeconds(time2);
    }

    private int convertTimeToSeconds(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int seconds = 0;

            if (parts.length == 3) {
                seconds = Integer.parseInt(parts[0]) * 3600 +
                          Integer.parseInt(parts[1]) * 60 +
                          Integer.parseInt(parts[2]);
            } else if (parts.length == 2) {
                seconds = Integer.parseInt(parts[0]) * 60 +
                          Integer.parseInt(parts[1]);
            }
            return seconds;
        } catch (Exception e) {
            return 0;
        }
    }
}