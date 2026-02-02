package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class SupportCenterPage extends BasePage {

    @FindBy(xpath = "//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'support')]")
    private List<WebElement> supportTitle;

    @FindBy(css = "input[type='search'], input[placeholder*='Search' i]")
    private List<WebElement> searchBox;

    public SupportCenterPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpenedInNewTab() {
        if (!anyDisplayed(supportTitle) && !anyDisplayed(searchBox)) {
            throw new AssertionError("Support Center page is not opened: no title/search visible.");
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
