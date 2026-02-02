package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class PressMediaPage extends BasePage {

    @FindBy(xpath = "//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press') " +
            "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'media')]")
    private List<WebElement> pressMediaHeader;

    public PressMediaPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpened() {
        if (!anyDisplayed(pressMediaHeader)) {
            throw new AssertionError("Press/Media page is not opened: header not visible.");
        }
    }

    private boolean anyDisplayed(List<WebElement> els) {
        if (els == null) return false;
        for (WebElement el : els) {
            try {
                if (el != null && el.isDisplayed()) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }
}
