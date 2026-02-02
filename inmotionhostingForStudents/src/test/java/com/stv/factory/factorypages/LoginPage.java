package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class LoginPage extends BasePage {

    private static final String HOME_URL = "https://www.inmotionhosting.com/";

    // "Login" header
    @FindBy(xpath = "//*[self::h1 or self::h2][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]")
    private List<WebElement> loginHeader;

    @FindBy(css = "input[type='email'], input[name*='user' i], input[id*='user' i]")
    private List<WebElement> usernameOrEmail;

    @FindBy(css = "input[type='password']")
    private List<WebElement> password;

    // Logo variants (PageFactory)
    @FindBy(css = "a[aria-label*='InMotion' i]")
    private List<WebElement> logoA;

    @FindBy(css = "a[href='/'], a[href='https://www.inmotionhosting.com/']")
    private List<WebElement> logoB;

    @FindBy(xpath = "//img[contains(@alt,'InMotion')]/ancestor::a[1]")
    private List<WebElement> logoImgParent;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void assertOpened() {
        if (!anyDisplayed(loginHeader) && !anyDisplayed(usernameOrEmail) && !anyDisplayed(password)) {
            throw new AssertionError("Login page is not opened: no login header/email/password fields visible.");
        }
    }

    public HomePage returnHome() {
        // 1) try click logo (any variant)
        try {
            WebElement logo = firstClickable(logoA);
            if (logo == null) logo = firstClickable(logoImgParent);
            if (logo == null) logo = firstClickable(logoB);

            if (logo != null) {
                safeClick(logo);
                waitForDomReady();
                return new HomePage(driver);
            }
        } catch (Exception ignored) {
            // fall through
        }

        // 2) hard fallback
        driver.get(HOME_URL);
        waitForDomReady();
        return new HomePage(driver);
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

    private WebElement firstClickable(List<WebElement> els) {
        if (els == null) return null;
        for (WebElement el : els) {
            try {
                if (el != null && el.isDisplayed() && el.isEnabled()) return el;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }
}
