package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BasketPage extends BasePage {


    // --- CART/CHECKOUT PAGE "anchors" ---
    @FindBy(css =
            "div.cart-item, tr.cart_item, [data-testid*='cart-item' i], " +
                    "[class*='cart' i] [class*='item' i], [class*='cart' i] [class*='product' i]"
    )
    private List<WebElement> cartItems;

    // common empty cart hints
    @FindBy(xpath =
            "//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'your cart is empty') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'cart is empty') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'empty cart') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'no items')]"
    )
    private List<WebElement> emptyHints;

    @FindBy(css = "a.remove, button.remove, [aria-label*='remove' i], [aria-label*='delete' i]")
    private List<WebElement> removeByCss;

    @FindBy(xpath =
            "//*[self::a or self::button][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'remove') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete') " +
                    "or normalize-space(.)='×' or normalize-space(.)='✕' or normalize-space(.)='x']"
    )
    private List<WebElement> removeByText;

    @FindBy(xpath =
            "//mat-icon[" +
                    "contains(@class,'remove-cart-item') " +
                    "or translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='remove' " +
                    "or normalize-space(.)='delete'" +
                    "]/ancestor::*[self::button or self::a or @role='button'][1]"
    )
    private List<WebElement> removeButtons;

    // delete icons themselves
    @FindBy(xpath =
            "//mat-icon[normalize-space(.)='delete' " +
                    "or translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='remove' " +
                    "or contains(@class,'remove-cart-item')]"
    )
    private List<WebElement> deleteIcons;

    public BasketPage(WebDriver driver) {
        super(driver);
    }

    // ====================== PUBLIC API ======================

    /**
     * Assumes we are ALREADY on basket/checkout page.
      (Open it from HomePage via click on cart icon/link.)
     */
    public BasketPage assertBasketHasAtLeastOneItem() {
        waitPageReady();

        long end = System.currentTimeMillis() + Duration.ofSeconds(20).toMillis();
        while (System.currentTimeMillis() < end) {
            if (hasItemsNow()) return this;
            if (isEmptyNow()) break;
            sleep(300);
        }

        if (!hasItemsNow()) {
            throw new AssertionError("Basket seems empty (no cart items found). Current URL: " + driver.getCurrentUrl());
        }
        return this;
    }

    /**
      Removes one domain registration item (or any first removable line).
     */
    public BasketPage removeDomainRegistrationInstance() {
        waitPageReady();

        if (isNotFound() || isEmptyNow()) return this;

        if (anyDisplayed(deleteIcons)) {
            WebElement icon = firstDisplayed(deleteIcons);
            if (icon != null) {
                WebElement clickable = findClickableAncestor(icon);
                clickSafely(clickable);
                waitCartRerender();
                return this;
            }
        }

        if (clickFirstClickable(removeButtons)) {
            waitCartRerender();
            return this;
        }
        if (clickFirstClickable(removeByCss)) {
            waitCartRerender();
            return this;
        }
        if (clickFirstClickable(removeByText)) {
            waitCartRerender();
            return this;
        }

        throw new NoSuchElementException(
                "Could not remove cart item: no Remove/Delete controls were clickable. URL: " + driver.getCurrentUrl()
        );
    }

    public BasketPage assertBasketEmpty() {
        waitPageReady();

        boolean emptyMsg = anyDisplayed(emptyHints);
        boolean noRows = !anyDisplayed(cartItems);

        if (!emptyMsg && !noRows) {
            throw new AssertionError("Basket is NOT empty (items still present). URL: " + driver.getCurrentUrl());
        }
        return this;
    }

    // ====================== INTERNAL HELPERS ======================

    private boolean isNotFound() {
        try {
            String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
            return body.contains("can't be found") || body.contains("oops!");
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasItemsNow() {
        return anyDisplayed(cartItems);
    }

    private boolean isEmptyNow() {
        return anyDisplayed(emptyHints) || !anyDisplayed(cartItems);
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

    private WebElement firstDisplayed(List<WebElement> els) {
        if (els == null) return null;
        for (WebElement el : els) {
            try {
                if (el != null && el.isDisplayed()) return el;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private WebElement findClickableAncestor(WebElement from) {

        try {
            return from.findElement(By.xpath("ancestor::*[self::button or self::a or @role='button'][1]"));
        } catch (Exception ignored) {
        }
        // if not found, return the icon itself (still can be clickable)
        return from;
    }

    private void clickSafely(WebElement el) {
        if (el == null) throw new NoSuchElementException("Clickable element is null");

        try {
            scrollTo(el);
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(el))
                    .click();
        } catch (Exception e) {
            // overlay/intercept/etc -> JS click
            jsClick(el);
        }
    }

    private boolean clickFirstClickable(List<WebElement> els) {
        if (els == null) return false;

        for (WebElement el : els) {
            try {
                if (el == null) continue;
                if (!el.isDisplayed() || !el.isEnabled()) continue;

                clickSafely(el);
                return true;
            } catch (StaleElementReferenceException ignored) {
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private void scrollTo(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center', inline:'center'});", el
            );
        } catch (Exception ignored) {}
    }

    private void waitCartRerender() {
        waitPageReady();
        sleep(800);
    }

    private void waitPageReady() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState"))
            );
        } catch (Exception ignored) {}
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
