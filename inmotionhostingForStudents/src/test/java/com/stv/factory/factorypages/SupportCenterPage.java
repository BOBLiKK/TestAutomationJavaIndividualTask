package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SupportCenterPage extends BasePage {

    private final By supportTitle = By.xpath("//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'support')]");
    private final By searchBox = By.cssSelector("input[type='search'], input[placeholder*='Search' i]");

    public SupportCenterPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpenedInNewTab() {
        visibleAny(supportTitle, searchBox);
    }
}
