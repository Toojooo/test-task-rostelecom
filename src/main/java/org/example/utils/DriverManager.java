package org.example.utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.URL;
import java.time.Duration;
import java.util.Optional;

public class DriverManager {
    private static AppiumDriver driver;

    public static void initDriver() {
        try {
            logInfo("Запуск драйвера ");

            DesiredCapabilities caps = new DesiredCapabilities();

            caps.setCapability("platformName", ConfigManager.getPlatformName());
            caps.setCapability("appium:automationName", ConfigManager.getAutomationName());
            caps.setCapability("appium:deviceName", ConfigManager.getDeviceName());
            caps.setCapability("appium:platformVersion", ConfigManager.getPlatformVersion());
            caps.setCapability("appium:noReset", true);
            caps.setCapability("appium:autoGrantPermissions", true);
            caps.setCapability("appium:newCommandTimeout", 60);

            if (!ConfigManager.getAppPackage().isEmpty()) {
                caps.setCapability("appium:appPackage", ConfigManager.getAppPackage());
            }
            if (!ConfigManager.getAppActivity().isEmpty()) {
                caps.setCapability("appium:appActivity", ConfigManager.getAppActivity());
            }

            logInfo("Подключение к Appium Server: " + ConfigManager.getAppiumServerUrl());

            driver = new AndroidDriver(new URL(ConfigManager.getAppiumServerUrl()), caps);
            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(ConfigManager.getImplicitWaitTimeout()));

            logInfo("Драйвер запущен");

        } catch (Exception e) {
            logError("Ошибка при запуске драйвера: " + e.getMessage());
            throw new RuntimeException("Не удалось запустить драйвер", e);
        }
    }

    public static void initDriverWithApp(String appPackage, String appActivity) {
        try {
            logInfo("Запуск драйвера с приложением: " + appPackage);

            DesiredCapabilities caps = new DesiredCapabilities();
            caps.setCapability("platformName", ConfigManager.getPlatformName());
            caps.setCapability("appium:automationName", ConfigManager.getAutomationName());
            caps.setCapability("appium:deviceName", ConfigManager.getDeviceName());
            caps.setCapability("appium:platformVersion", ConfigManager.getPlatformVersion());
            caps.setCapability("appium:noReset", true);
            caps.setCapability("appium:autoGrantPermissions", true);
            caps.setCapability("appium:appPackage", appPackage);
            caps.setCapability("appium:appActivity", appActivity);

            driver = new AndroidDriver(new URL(ConfigManager.getAppiumServerUrl()), caps);
            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(ConfigManager.getImplicitWaitTimeout()));

            logInfo("Драйвер с приложением запущен");

        } catch (Exception e) {
            logError("Ошибка при запуске драйвера с приложением: " + e.getMessage());
            throw new RuntimeException("Не удалось запустить драйвер", e);
        }
    }

    public static AppiumDriver getDriver() {
        return Optional.ofNullable(driver)
                .orElseThrow(() -> new IllegalStateException(
                        "[ERROR] Драйвер не инициализирован!"));
    }

    public static void quitDriver() {
        Optional.ofNullable(driver).ifPresent(d -> {
            try {
                d.quit();
                logInfo("Драйвер закрыт");
            } catch (Exception e) {
                logError("Ошибка при закрытии драйвера: " + e.getMessage());
            } finally {
                driver = null;
            }
        });
    }

    private static void logInfo(String message) {
        System.out.println("[INFO] " + message);
    }

    private static void logError(String message) {
        System.err.println("[ERROR] " + message);
    }
}