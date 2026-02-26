package org.example.utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static Properties properties = new Properties();
    private static boolean loaded = false;

    private ConfigManager() {}

    static {
        loadProperties();
    }

    private static void loadProperties() {
        String configFile = System.getProperty("config.file", "config.properties");

        try (InputStream input = ConfigManager.class.getClassLoader()
                .getResourceAsStream(configFile)) {

            if (input == null) {
                System.err.println("[ERROR] Конфиг файл не найден: " + configFile);
                return;
            }

            properties.load(input);
            loaded = true;
            System.out.println("[INFO] Конфигурация загружена из: " + configFile);

        } catch (Exception e) {
            System.err.println("[ERROR] Ошибка загрузки конфига: " + e.getMessage());
        }
    }

    public static String getAppiumServerUrl() {
        return properties.getProperty("appium.server.url", "http://127.0.0.1:4723");
    }

    public static String getPlatformName() {
        return properties.getProperty("platform.name", "Android");
    }

    public static String getAutomationName() {
        return properties.getProperty("automation.name", "UiAutomator2");
    }

    public static String getDeviceName() {
        return properties.getProperty("device.name", "AndroidDevice");
    }

    public static String getPlatformVersion() {
        return properties.getProperty("platform.version", "11.0");
    }

    public static int getImplicitWaitTimeout() {
        return Integer.parseInt(properties.getProperty("implicit.wait.timeout", "10"));
    }

    public static int getExplicitWaitTimeout() {
        return Integer.parseInt(properties.getProperty("explicit.wait.timeout", "15"));
    }

    public static String getAppPackage() {
        return properties.getProperty("app.package", "");
    }

    public static String getAppActivity() {
        return properties.getProperty("app.activity", "");
    }

    public static void reload() {
        properties.clear();
        loadProperties();
    }

    public static boolean isLoaded() {
        return loaded;
    }

    public static Properties getAllProperties() {
        return properties;
    }
}