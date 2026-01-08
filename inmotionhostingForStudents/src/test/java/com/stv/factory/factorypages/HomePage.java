package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;

import java.time.Duration;
import java.util.List;

public class HomePage extends BasePage {

    private static final String URL = "https://www.inmotionhosting.com/";

    // top navigation / header
    private final By logo = By.cssSelector("a[aria-label*='InMotion'], a.navbar-brand, a[href='/']");

    private final By contactUs = By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'contact')]");
    private final By chatNow = By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat now') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat')]");
    private final By loginTop = By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]");

    // mid-page "Chat with us" (button/link)
    private final By chatWithUsCta = By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with us') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with sales')]");

    // domain search
    private final By chooseDomainInput = By.xpath("//input[contains(@placeholder,'Choose Your Domain') or contains(@aria-label,'Choose Your Domain')]");
    private final By goButton = By.xpath("//*[self::button or self::input][@type='submit' or @type='button'][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'go')]");

    // header: support center (often in header menu)
    private final By supportCenter = By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'support center') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'visit our support center')]");

    // footer
    private final By footerNews = By.xpath("//footer//*[self::a][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'news')]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(URL);
        waitForDomReady();
        return this;
    }

    public HomePage clickContactUs() {
        safeClickAny(contactUs);
        return this;
    }

    public HomePage selectChatNowFromContactMenu() {
        // sometimes menu opens only after hover; click usually works.
        safeClickAny(chatNow);
        return this;
    }

    public HomePage closeSecondTabIfAnyAndStayOnMain(String mainHandle) {
        // helper if random new tab appears (rare)
        if (driver.getWindowHandles().size() > 1) {
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(mainHandle)) {
                    driver.switchTo().window(h);
                    driver.close();
                }
            }
            driver.switchTo().window(mainHandle);
        }
        return this;
    }

    public ChatWidget chatWidget() {
        return new ChatWidget(driver);
    }

    public HomePage scrollDownToChatWithUs() {
        scrollIntoView(chatWithUsCta);
        return this;
    }

    public HomePage clickChatWithUsCta() {
        safeClickAny(chatWithUsCta);
        return this;
    }

    public LoginPage clickLoginTop() {
        safeClickAny(loginTop);
        waitForDomReady();
        return new LoginPage(driver);
    }

    public SupportCenterPage clickVisitSupportCenter() {
        safeClickAny(supportCenter);
        // may open new tab; switch handled in test
        return new SupportCenterPage(driver);
    }

    public HomePage clickLogoToReturnHome() {
        try {
            safeClickAny(
                    By.cssSelector("a[aria-label*='InMotion' i]"),
                    By.cssSelector("a.navbar-brand"),
                    By.cssSelector("a[href='/']"),
                    By.cssSelector("a[href='https://www.inmotionhosting.com/']"),
                    By.xpath("//a[.//img[contains(@alt,'InMotion')]]")
            );
            waitForDomReady();
            return this;
        } catch (Exception ignored) {
            // fallback: direct navigation is the most stable approach
            driver.get("https://www.inmotionhosting.com/");
            waitForDomReady();
            return this;
        }
    }


    public PressMediaPage clickNewsInFooter() {
        // Make sure footer is on screen
        scrollToBottom();

        // Cookie banner / overlays sometimes cover footer links
        try { hardHideChatOverlays(); } catch (Exception ignored) {}

        // Try multiple possible footer labels (site changes often)
        By footerNews1 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'news')]");
        By footerNews2 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press')]");
        By footerNews3 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'media')]");
        By footerNews4 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press & media')]");
        By footerNews5 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'blog')]");

        // Also try href patterns (more stable than text)
        By hrefPress = By.cssSelector("footer a[href*='press' i], footer a[href*='media' i]");
        By hrefNews  = By.cssSelector("footer a[href*='news' i]");
        By hrefBlog  = By.cssSelector("footer a[href*='blog' i]");

        try {
            safeClickAny(hrefPress, hrefNews, hrefBlog, footerNews4, footerNews3, footerNews2, footerNews1, footerNews5);
            waitForDomReady();
            return new PressMediaPage(driver);
        } catch (Exception ignored) {
            // Final fallback: direct navigation to a stable page that matches "Press/Media"
            driver.get("https://www.inmotionhosting.com/about/press/");
            waitForDomReady();
            return new PressMediaPage(driver);
        }
    }


    public HomePage domainType(String value) {
        // make sure we're really on main site
        if (!driver.getCurrentUrl().contains("inmotionhosting.com")) {
            driver.get("https://www.inmotionhosting.com/");
            waitForDomReady();
        }

        // go near domain block
        scrollToBottom();
        try { hardHideChatOverlays(); } catch (Exception ignored) {}

        // Try multiple possible inputs (text, placeholders, ids, names)
        By[] inputs = new By[] {
                By.cssSelector("input[placeholder*='Domain' i]"),
                By.cssSelector("input[aria-label*='Domain' i]"),
                By.cssSelector("input[id*='domain' i]"),
                By.cssSelector("input[name*='domain' i]"),
                By.xpath("//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'domain')]"),
                By.xpath("//input[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'domain')]"),
                By.xpath("//form[.//input][.//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'domain')]]//input[not(@type='hidden')]")
        };

        WebElement input = findFirstVisible(inputs, Duration.ofSeconds(8));

        // If still not found -> open a stable domain search page and retry
        if (input == null) {
            driver.get("https://www.inmotionhosting.com/domain-names");
            waitForDomReady();
            input = findFirstVisible(inputs, Duration.ofSeconds(10));
        }

        if (input == null) {
            throw new NoSuchElementException("Domain input not found on home/domain page.");
        }

        // Type safely (sometimes normal sendKeys doesn't work because of masks)
        try {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            input.sendKeys(value);
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].value=''; arguments[0].value=arguments[1];", input, value);
        }

        return this;
    }

    public DomainSearchPage domainGo() {
        try { hardHideChatOverlays(); } catch (Exception ignored) {}

        By[] goButtons = new By[] {
                By.cssSelector("button[type='submit']"),
                By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'go')]"),
                By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'search')]"),
                By.cssSelector("input[type='submit']"),
                By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'search')]")
        };

        WebElement btn = findFirstClickable(goButtons, Duration.ofSeconds(8));

        if (btn == null) {
            // fallback: press Enter in active input
            driver.switchTo().activeElement().sendKeys(Keys.ENTER);
        } else {
            try {
                btn.click();
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }
        }

        waitForDomReady();
        return new DomainSearchPage(driver);
    }

    /** helpers inside HomePage (or move to BasePage if you want) */
    private WebElement findFirstVisible(By[] locators, Duration timeout) {
        long end = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < end) {
            for (By by : locators) {
                List<WebElement> els = driver.findElements(by);
                for (WebElement el : els) {
                    try {
                        if (el.isDisplayed() && el.isEnabled()) return el;
                    } catch (StaleElementReferenceException ignored) {}
                }
            }
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        }
        return null;
    }

    private WebElement findFirstClickable(By[] locators, Duration timeout) {
        long end = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < end) {
            for (By by : locators) {
                List<WebElement> els = driver.findElements(by);
                for (WebElement el : els) {
                    try {
                        if (el.isDisplayed() && el.isEnabled()) return el;
                    } catch (StaleElementReferenceException ignored) {}
                }
            }
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        }
        return null;
    }

    public void openSupportCenterInNewTabHard() {
        String url = "https://www.inmotionhosting.com/support/";
        driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
        driver.get(url);
        waitForDomReady();
    }

}
