package org.example.alchemy;

import org.openqa.selenium.By;

public class AlchemyLocators {

    private AlchemyLocators() {}

    public static final By ALCHEMY_ICON = By.xpath("//android.widget.TextView[@text='Alchemy' and @content-desc='Alchemy']");
    public static final By PLAY_BUTTON = By.xpath("//android.widget.Button[@bounds='[381,830][699,962]']");
    public static final By HINTS_BUTTON = By.xpath("//android.widget.Button[@bounds='[22,193][132,303]']");
    public static final By GET_HINTS_BUTTON = By.xpath("//android.widget.Button[@bounds='[680,928][924,1038]']");
    public static final By HINTS_COUNTER = By.xpath("//android.widget.TextView[contains(@text, 'Hints')]");
}
