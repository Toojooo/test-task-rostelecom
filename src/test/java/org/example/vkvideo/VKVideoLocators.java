package org.example.vkvideo;

import org.openqa.selenium.By;

public class VKVideoLocators {

    private VKVideoLocators() {}

    public static final By SKIP_BUTTON = By.id("com.vk.vkvideo:id/fast_login_tertiary_btn");
    public static final By FIRST_VIDEO = By.id("com.vk.vkvideo:id/content");
    public static final By VIDEO_TIME = By.id("com.vk.vkvideo:id/current_progress");
    public static final By VIDEO_PLAYER = By.id("com.vk.vkvideo:id/video_subtitles");
    public static final By VK_ICON = By.xpath("//android.widget.TextView[@text='VK Video' or @text='VK Видео']");
    public static final By MAIN_CONTAINER = By.id("com.vk.vkvideo:id/cl_root_container");
}
