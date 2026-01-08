package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BasketPage extends BasePage {

    private static final String HOME_URL = "https://www.inmotionhosting.com/";
    private static final String CART_URL = "https://www.inmotionhosting.com/cart/";

    // Cart icon candidates (header)
    private final List<By> basketIconCandidates = List.of(
            By.cssSelector("a[href*='cart' i]"),
            By.cssSelector("a[href*='checkout' i]"),
            By.cssSelector("a[aria-label*='cart' i]"),
            By.cssSelector("a[aria-label*='basket' i]"),
            By.cssSelector("button[aria-label*='cart' i]"),
            By.cssSelector("[data-testid*='cart' i]"),
            By.cssSelector("a[href='/cart/']"),
            By.cssSelector("a[href='/cart']"),
            By.cssSelector("a[href*='/cart' i]"),
            By.cssSelector("a[href*='/checkout' i]")
    );

    // Mini-cart / drawer indicators (when cart opens as overlay)
    private final List<By> miniCartIndicators = List.of(
            By.cssSelector("[class*='mini-cart' i]"),
            By.cssSelector("[class*='minicart' i]"),
            By.cssSelector("[class*='cart-drawer' i]"),
            By.cssSelector("[class*='cart-drawer' i][aria-hidden='false']"),
            By.cssSelector("[role='dialog'] [class*='cart' i]"),
            By.xpath("//*[contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'mini') and contains(translate(@class,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'cart')]")
    );

    // Buttons inside mini cart to go to full cart/checkout
    private final List<By> miniCartGoButtons = List.of(
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'view cart')]"),
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'cart')]"),
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'checkout')]"),
            By.cssSelector("a[href*='/cart' i]"),
            By.cssSelector("a[href*='/checkout' i]")
    );

    // Empty cart hints
    private final List<By> emptyHints = List.of(
            By.xpath("//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'your cart is empty')]"),
            By.xpath("//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'cart is empty')]"),
            By.xpath("//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no items')]"),
            By.xpath("//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'empty cart')]")
    );

    // Product rows on cart/checkout pages
    private final List<By> productRowCandidates = List.of(
            By.cssSelector("div.cart-item"),
            By.cssSelector("tr.cart_item"),
            By.cssSelector("tr[class*='cart' i]"),
            By.cssSelector("[data-testid*='cart-item' i]"),
            By.cssSelector("[class*='cart' i] [class*='item' i]")
    );

    // Remove buttons/links (covering WooCommerce-ish + custom UIs)
    private final List<By> removeCandidates = List.of(
            // classic "Remove" text
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'remove')]"),
            By.xpath("//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]"),

            // aria-labels
            By.cssSelector("[aria-label*='remove' i]"),
            By.cssSelector("[aria-label*='delete' i]"),

            // common classes
            By.cssSelector("a.remove"),
            By.cssSelector("button.remove"),
            By.cssSelector("button[class*='remove' i]"),
            By.cssSelector("a[class*='remove' i]"),

            // icon / close controls inside cart item
            By.cssSelector("button[title*='remove' i]"),
            By.cssSelector("a[title*='remove' i]"),
            By.xpath("//*[self::button or self::a][normalize-space(.)='×' or normalize-space(.)='✕' or normalize-space(.)='x']")
    );

    public BasketPage(WebDriver driver) {
        super(driver);
    }

    // ====================== PUBLIC API ======================

    public BasketPage openBasket() {
        try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}

        String beforeUrl = safeUrl();

        // 1) click cart icon (may open mini cart)
        boolean clicked = tryClickAny(basketIconCandidates, Duration.ofSeconds(8));

        // small wait for overlay/navigation
        sleep(400);

        // 2) If it navigated to cart/checkout => good
        if (looksLikeCartPage()) {
            waitAnyPageLoaded();
            return this;
        }

        // 3) If mini-cart appeared, click "View Cart / Checkout"
        if (clicked && existsAny(miniCartIndicators, Duration.ofSeconds(2))) {
            tryClickAny(miniCartGoButtons, Duration.ofSeconds(6));
            sleep(300);

            if (looksLikeCartPage()) {
                waitAnyPageLoaded();
                return this;
            }
        }

        // 4) If still not on cart page (URL didn't change), force open cart page
        // (this is the reliable path)
        if (safeUrl().equals(beforeUrl) || !looksLikeCartPage()) {
            driver.navigate().to(CART_URL);
            waitAnyPageLoaded();
        }

        return this;
    }

    public BasketPage assertBasketHasAtLeastOneItem() {
        // safest check: open cart page and wait for rows OR absence of empty hint
        openBasket();

        long end = System.currentTimeMillis() + Duration.ofSeconds(25).toMillis();
        while (System.currentTimeMillis() < end) {
            if (hasAnyProductRows()) return this;
            if (existsAny(emptyHints, Duration.ofSeconds(1))) {
                // keep waiting a bit: sometimes renders "empty" briefly
                sleep(300);
            } else {
                sleep(250);
            }
        }

        throw new AssertionError("Basket seems empty (no cart items found on cart page).");
    }

    public BasketPage removeDomainRegistrationInstance() {
        // guarantee we are on a real cart/checkout page
        openBasket();
        if (!looksLikeCartPage()) {
            driver.navigate().to(CART_URL);
            waitAnyPageLoaded();
        }

        // If already empty - ok
        if (isEmptyNow()) return this;

        // Try removing up to a few attempts
        for (int attempt = 0; attempt < 6; attempt++) {

            // 1) prefer clicking remove inside a product row (less risk hitting header/footer)
            if (tryRemoveInsideFirstVisibleCartItem()) {
                waitCartRerender();
                if (isEmptyNow()) return this;
                continue;
            }

            // 2) fallback: click any visible remove candidate
            if (tryClickAny(removeCandidates, Duration.ofSeconds(6))) {
                waitCartRerender();
                if (isEmptyNow()) return this;
                continue;
            }

            // 3) fallback: JS click any found remove element
            if (tryJsClickFirst(removeCandidates)) {
                waitCartRerender();
                if (isEmptyNow()) return this;
            }

            // nothing clickable this round
            break;
        }

        // final check
        if (!isEmptyNow()) {
            throw new NoSuchElementException("Could not remove cart item: no 'Remove/Delete/X' controls were clickable.");
        }
        return this;
    }

    public BasketPage assertBasketEmpty() {
        openBasket();

        boolean emptyMsg = existsAny(emptyHints, Duration.ofSeconds(6));
        boolean noRows = !hasAnyProductRows();

        if (!emptyMsg && !noRows) {
            throw new AssertionError("Basket is NOT empty (items still present).");
        }
        return this;
    }

    public HomePage returnHomeViaLogo() {
        try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
        driver.navigate().to(HOME_URL);
        waitHomeLoaded();
        return new HomePage(driver);
    }

    // ====================== INTERNAL REMOVE HELPERS ======================

    private boolean tryRemoveInsideFirstVisibleCartItem() {
        // Find first visible cart item row
        WebElement row = findFirstVisible(productRowCandidates);
        if (row == null) return false;

        // Within that row, search remove controls
        List<By> innerRemove = List.of(
                By.cssSelector("a.remove"),
                By.cssSelector("button.remove"),
                By.cssSelector("[aria-label*='remove' i]"),
                By.cssSelector("[aria-label*='delete' i]"),
                By.xpath(".//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'remove')]"),
                By.xpath(".//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]"),
                By.xpath(".//*[self::button or self::a][normalize-space(.)='×' or normalize-space(.)='✕' or normalize-space(.)='x']")
        );

        for (By by : innerRemove) {
            try {
                List<WebElement> els = row.findElements(by);
                for (WebElement el : els) {
                    if (el == null) continue;
                    if (!el.isDisplayed() || !el.isEnabled()) continue;
                    scrollIntoView(el);
                    safeClick(el);
                    return true;
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    private void safeClick(WebElement el) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(ExpectedConditions.elementToBeClickable(el));
            el.click();
        } catch (Exception e) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
            } catch (Exception ignored) {}
        }
    }

    private void scrollIntoView(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'center'});", el);
        } catch (Exception ignored) {}
    }

    private boolean tryJsClickFirst(List<By> locators) {
        for (By by : locators) {
            try {
                List<WebElement> els = driver.findElements(by);
                for (WebElement el : els) {
                    if (el == null) continue;
                    if (!el.isDisplayed()) continue;
                    scrollIntoView(el);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
                    return true;
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    private WebElement findFirstVisible(List<By> locators) {
        for (By by : locators) {
            try {
                List<WebElement> els = driver.findElements(by);
                for (WebElement el : els) {
                    if (el != null && el.isDisplayed()) return el;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    // ====================== STATE / CHECKS ======================

    private boolean looksLikeCartPage() {
        String url = safeUrl().toLowerCase();
        return url.contains("/cart") || url.contains("cart") || url.contains("checkout");
    }

    private boolean hasAnyProductRows() {
        return existsAny(productRowCandidates, Duration.ofSeconds(3));
    }

    private boolean isEmptyNow() {
        return existsAny(emptyHints, Duration.ofSeconds(2)) || !hasAnyProductRows();
    }

    private void waitCartRerender() {
        waitAnyPageLoaded();
        sleep(800);
    }

    private void waitHomeLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(25)).until(d -> {
            String url = safeUrl().toLowerCase();
            return url.startsWith("https://www.inmotionhosting.com") && !url.contains("/cart") && !url.contains("checkout");
        });
    }

    private void waitAnyPageLoaded() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(25)).until(d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState"))
            );
        } catch (Exception ignored) {}
    }

    private boolean existsAny(List<By> locators, Duration timeout) {
        long end = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < end) {
            for (By by : locators) {
                try {
                    List<WebElement> els = driver.findElements(by);
                    for (WebElement el : els) {
                        if (el != null && el.isDisplayed()) return true;
                    }
                } catch (Exception ignored) {}
            }
            sleep(200);
        }
        return false;
    }

    private boolean tryClickAny(List<By> locators, Duration timeout) {
        long end = System.currentTimeMillis() + timeout.toMillis();

        while (System.currentTimeMillis() < end) {
            for (By by : locators) {
                try {
                    List<WebElement> els = driver.findElements(by);
                    for (WebElement el : els) {
                        if (el == null) continue;
                        if (!el.isDisplayed() || !el.isEnabled()) continue;

                        scrollIntoView(el);
                        safeClick(el);
                        return true;
                    }
                } catch (StaleElementReferenceException ignored) {
                } catch (Exception ignored) {
                }
            }
            sleep(200);
        }
        return false;
    }

    private String safeUrl() {
        try { return driver.getCurrentUrl(); } catch (Exception e) { return ""; }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
