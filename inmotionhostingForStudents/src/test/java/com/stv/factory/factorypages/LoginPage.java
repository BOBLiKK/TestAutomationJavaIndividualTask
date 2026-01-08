package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final String HOME_URL = "https://www.inmotionhosting.com/";

    private final By loginHeader = By.xpath("//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]");
    private final By usernameOrEmail = By.cssSelector("input[type='email'], input[name*='user' i], input[id*='user' i]");
    private final By password = By.cssSelector("input[type='password']");

    // broader logo candidates (login pages sometimes have different header)
    private final By logoA = By.cssSelector("a[aria-label*='InMotion' i]");
    private final By logoB = By.cssSelector("a[href='/'], a[href='https://www.inmotionhosting.com/']");
    private final By logoImgParent = By.xpath("//img[contains(@alt,'InMotion')]/ancestor::a[1]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpened() {
        visibleAny(loginHeader, usernameOrEmail, password);
    }

    public HomePage returnHome() {
        // 1) try click logo (any variant)
        try {
            safeClickAny(logoA, logoImgParent, logoB);
            waitForDomReady();
            return new HomePage(driver);
        } catch (Exception ignored) {
            // 2) fallback: go directly
            driver.get(HOME_URL);
            waitForDomReady();
            return new HomePage(driver);
        }
    }
}
