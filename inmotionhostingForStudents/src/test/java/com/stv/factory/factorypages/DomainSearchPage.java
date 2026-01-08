package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class DomainSearchPage extends BasePage {

    public DomainSearchPage(WebDriver driver) {
        super(driver);
    }

    public BasketPage selectAnyAvailablePlan() {
        waitForResultsPage();

        // try to dismiss overlays (chat/cookie)
        try { hardHideChatOverlays(); } catch (Exception ignored) {}
        try { acceptCookiesIfPresent(); } catch (Exception ignored) {}

        // 1) Prefer actions inside result rows/cards (buttons/links)
        List<By> candidates = new ArrayList<>();

        // Most common button texts on such flows
        candidates.add(By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add')]"));
        candidates.add(By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'add')]"));

        candidates.add(By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'select')]"));
        candidates.add(By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'select')]"));

        candidates.add(By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'continue')]"));
        candidates.add(By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'continue')]"));

        candidates.add(By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'buy')]"));
        candidates.add(By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'buy')]"));

        candidates.add(By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'get started')]"));
        candidates.add(By.xpath("//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'get started')]"));

        // Some pages use data-testid / aria-label
        candidates.add(By.cssSelector("button[aria-label*='Add' i]"));
        candidates.add(By.cssSelector("button[aria-label*='Select' i]"));
        candidates.add(By.cssSelector("a[aria-label*='Add' i]"));
        candidates.add(By.cssSelector("a[aria-label*='Select' i]"));

        WebElement action = findFirstClickable(candidates, Duration.ofSeconds(12));

        if (action == null) {
            // 2) Last resort: pick any visible enabled button that looks like CTA
            action = findAnyCtaButton(Duration.ofSeconds(8));
        }

        if (action == null) {
            throw new TimeoutException("No clickable plan/CTA found on domain results page.");
        }

        safeClick(action);

        // After selection, usually goes to cart/basket/checkout page
        waitForAfterSelection();
        return new BasketPage(driver);
    }

    private void waitForResultsPage() {
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            String title = "";
            try { title = d.getTitle().toLowerCase(); } catch (Exception ignored) {}
            return url.contains("domain") || url.contains("cart") || title.contains("domain");
        });
    }

    private WebElement findFirstClickable(List<By> locators, Duration timeout) {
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
            sleep(200);
        }
        return null;
    }

    private WebElement findAnyCtaButton(Duration timeout) {
        long end = System.currentTimeMillis() + timeout.toMillis();
        while (System.currentTimeMillis() < end) {
            List<WebElement> buttons = driver.findElements(By.cssSelector("button, a[role='button'], a.btn, button.btn"));
            for (WebElement b : buttons) {
                try {
                    if (!b.isDisplayed() || !b.isEnabled()) continue;
                    String txt = (b.getText() == null ? "" : b.getText()).trim().toLowerCase();
                    if (txt.isEmpty()) continue;

                    if (txt.contains("add") || txt.contains("select") || txt.contains("continue")
                            || txt.contains("buy") || txt.contains("get started") || txt.contains("checkout")) {
                        return b;
                    }
                } catch (StaleElementReferenceException ignored) {}
            }
            sleep(200);
        }
        return null;
    }

    private void safeClick(WebElement el) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8)).until(ExpectedConditions.elementToBeClickable(el));
            el.click();
        } catch (Exception e) {
            // JS click fallback (overlays / intercepted click)
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    private void waitForAfterSelection() {
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> {
            String url = d.getCurrentUrl().toLowerCase();
            // typical transitions
            return url.contains("cart") || url.contains("checkout") || url.contains("basket")
                    || url.contains("configure") || url.contains("order");
        });
    }

    private void acceptCookiesIfPresent() {
        List<By> cookieBtns = List.of(
                By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'accept')]"),
                By.xpath("//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'agree')]")
        );
        for (By by : cookieBtns) {
            List<WebElement> els = driver.findElements(by);
            for (WebElement el : els) {
                try {
                    if (el.isDisplayed() && el.isEnabled()) {
                        safeClick(el);
                        return;
                    }
                } catch (Exception ignored) {}
            }
        }
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
