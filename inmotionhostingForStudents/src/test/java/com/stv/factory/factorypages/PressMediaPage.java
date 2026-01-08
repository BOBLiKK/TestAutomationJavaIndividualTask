package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PressMediaPage extends BasePage {

    private final By pressMediaHeader = By.xpath("//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'media')]");

    public PressMediaPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpened() {
        visible(pressMediaHeader);
    }
}
