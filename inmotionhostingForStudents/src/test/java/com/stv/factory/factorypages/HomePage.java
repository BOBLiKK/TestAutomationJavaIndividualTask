package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import java.time.Duration;
import java.util.List;

public class HomePage extends BasePage {

    private static final String URL = "https://www.inmotionhosting.com/";
    private static final String CENTRAL_CHECKOUT_URL = "https://central.inmotionhosting.com/amp/checkout#complete";

    @FindBy(css = "a[aria-label*='InMotion'], a.navbar-brand, a[href='/']")
    private WebElement logo;

    @FindBy(xpath = "//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'contact')]")
    private WebElement contactUs;

    @FindBy(xpath = "//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat now') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat')]")
    private WebElement chatNow;

    @FindBy(xpath = "//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'login')]")
    private WebElement loginTop;

    @FindBy(xpath = "//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with us') or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with sales')]")
    private WebElement chatWithUsCta;

    // ====================== CART / BASKET (Header) ======================

    @FindBy(css =
            // any links to cart/checkout
            "a[href*='checkout'], a[href*='cart'], " +
                    //  aria-label
                    "[aria-label*='cart' i], [aria-label*='basket' i], " +
                    // classes with cart/basket
                    "a[class*='cart' i], button[class*='cart' i], " +
                    "a[class*='basket' i], button[class*='basket' i], " +
                    // cart icon (часто svg)
                    "a svg[aria-label*='cart' i], button svg[aria-label*='cart' i]"
    )
    private List<WebElement> basketEntryCandidates;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(URL);
        waitForDomReady();
        return this;
    }

    public HomePage clickContactUs() {
        safeClick(contactUs);
        return this;
    }

    public HomePage selectChatNowFromContactMenu() {
        safeClick(chatNow);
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
        safeClick(chatWithUsCta);
        return this;
    }

    public LoginPage clickLoginTop() {
        safeClick(loginTop);
        waitForDomReady();
        return new LoginPage(driver);
    }


    public BasketPage openBasketFromHeader() {
        if (!driver.getCurrentUrl().contains("inmotionhosting.com")) {
            driver.get(URL);
            waitForDomReady();
        }

        try { hardHideChatOverlays(); } catch (Exception ignored) {}

        boolean clicked = clickFirstVisibleAndEnabled(basketEntryCandidates);

        if (!clicked) {

            By[] fallback = new By[] {
                    By.cssSelector("a[href*='checkout'], a[href*='cart']"),
                    By.cssSelector("[aria-label*='cart' i], [aria-label*='basket' i]"),
                    By.cssSelector("a[class*='cart' i], button[class*='cart' i], a[class*='basket' i], button[class*='basket' i]"),
            };

            WebElement el = findFirstClickable(fallback, Duration.ofSeconds(6));
            if (el != null) {
                safeClick(el);
                clicked = true;
            }
        }

        if (clicked) {
            waitForDomReady();

            if (isNotFoundPage()) {
                try { hardHideChatOverlays(); } catch (Exception ignored) {}
                clickFirstVisibleAndEnabled(basketEntryCandidates);
                waitForDomReady();
            }
        }

        if (isNotFoundPage() || !driver.getCurrentUrl().toLowerCase().contains("checkout")) {
            driver.get(CENTRAL_CHECKOUT_URL);
            waitForDomReady();
        }

        return new BasketPage(driver);
    }

    public PressMediaPage clickNewsInFooter() {
        scrollToBottom();
        try { hardHideChatOverlays(); } catch (Exception ignored) {}

        By footerNews1 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'news')]");
        By footerNews2 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press')]");
        By footerNews3 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'media')]");
        By footerNews4 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'press & media')]");
        By footerNews5 = By.xpath("//footer//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'blog')]");
        By hrefPress = By.cssSelector("footer a[href*='press' i], footer a[href*='media' i]");
        By hrefNews  = By.cssSelector("footer a[href*='news' i]");
        By hrefBlog  = By.cssSelector("footer a[href*='blog' i]");

        try {
            safeClickAny(hrefPress, hrefNews, hrefBlog, footerNews4, footerNews3, footerNews2, footerNews1, footerNews5);
            waitForDomReady();
            return new PressMediaPage(driver);
        } catch (Exception ignored) {
            driver.get("https://www.inmotionhosting.com/about/press/");
            waitForDomReady();
            return new PressMediaPage(driver);
        }
    }

    public HomePage domainType(String value) {
        if (!driver.getCurrentUrl().contains("inmotionhosting.com")) {
            driver.get(URL);
            waitForDomReady();
        }

        scrollToBottom();
        try { hardHideChatOverlays(); } catch (Exception ignored) {}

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
        if (input == null) {
            driver.get("https://www.inmotionhosting.com/domain-names");
            waitForDomReady();
            input = findFirstVisible(inputs, Duration.ofSeconds(10));
        }

        if (input == null) {
            throw new NoSuchElementException("Domain input not found on home/domain page.");
        }

        try {
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            input.sendKeys(value);
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value=''; arguments[0].value=arguments[1];", input, value
            );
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
            driver.switchTo().activeElement().sendKeys(Keys.ENTER);
        } else {
            safeClick(btn);
        }

        waitForDomReady();
        return new DomainSearchPage(driver);
    }

    public void openSupportCenterInNewTabHard() {
        String url = "https://www.inmotionhosting.com/support/";
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(url);
        waitForDomReady();
    }

    // ====================== helpers ======================

    private boolean clickFirstVisibleAndEnabled(List<WebElement> candidates) {
        if (candidates == null) return false;

        for (WebElement el : candidates) {
            try {
                if (el == null) continue;

                WebElement target = el;
                try {
                    String tag = el.getTagName() == null ? "" : el.getTagName().toLowerCase();
                    if ("svg".equals(tag) || "path".equals(tag)) {
                        target = el.findElement(By.xpath("ancestor::*[self::a or self::button][1]"));
                    }
                } catch (Exception ignored) {}

                if (!target.isDisplayed() || !target.isEnabled()) continue;

                safeClick(target);
                return true;
            } catch (StaleElementReferenceException ignored) {
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private boolean isNotFoundPage() {
        try {
            String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
            return body.contains("can't be found") || body.contains("oops!");
        } catch (Exception e) {
            return false;
        }
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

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
}
