package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;
import java.util.List;

public class ChatWidget extends BasePage {

    @FindBy(css = "iframe")
    private List<WebElement> allIframes;

    // Common close buttons inside widgets/dialogs
    @FindBy(css = "[aria-label='Close'], [aria-label*='close' i]")
    private List<WebElement> closeByAria;

    // Fallback locators (some widgets don't expose aria-label nicely)
    private final By closeByTextOrMin = By.xpath(
            "//*[self::button or self::a]" +
                    "[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'close') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'minimize') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'dismiss')]"
    );

    private final By leaveButton = By.xpath(
            "//*[self::button or self::a]" +
                    "[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'leave')]"
    );

    public ChatWidget(WebDriver driver) {
        super(driver);
    }

    public void waitOpened() {
        wait.withTimeout(Duration.ofSeconds(15)).until(d ->
                !d.findElements(By.cssSelector(
                        "iframe[title*='chat' i],iframe[src*='chat' i],div[role='dialog'],section[role='dialog']"
                )).isEmpty()
        );
    }

    public void closeHard() {
        // 1) Try in default content
        tryClickCloseInCurrentContext();

        // 2) Try in all "chat-looking" iframes
        try {
            if (allIframes != null) {
                for (WebElement fr : allIframes) {
                    try {
                        String title = safeAttr(fr, "title");
                        String src = safeAttr(fr, "src");
                        String id = safeAttr(fr, "id");
                        String name = safeAttr(fr, "name");

                        String blob = (title + " " + src + " " + id + " " + name).toLowerCase();
                        if (!(blob.contains("chat") || blob.contains("intercom") || blob.contains("hubspot") || blob.contains("drift"))) {
                            continue;
                        }

                        driver.switchTo().frame(fr);
                        tryClickCloseInCurrentContext();
                    } catch (Exception ignored) {
                        // ignore
                    } finally {
                        driver.switchTo().defaultContent();
                    }
                }
            }
        } catch (Exception ignored) {
            driver.switchTo().defaultContent();
        }

        // 3) ESC spam
        try {
            actions.sendKeys(Keys.ESCAPE).perform();
            actions.sendKeys(Keys.ESCAPE).perform();
        } catch (Exception ignored) {}

        // 4) Hard hide overlays
        hardHideChatOverlays();
    }

    private void tryClickCloseInCurrentContext() {
        // A) Try PageFactory list first
        try {
            if (closeByAria != null) {
                for (WebElement el : closeByAria) {
                    if (isClickable(el)) {
                        safeClick(el);
                        return;
                    }
                }
            }
        } catch (Exception ignored) {}

        // B) Try text-based fallback buttons
        try {
            if (!driver.findElements(closeByTextOrMin).isEmpty()) {
                safeClickAny(closeByTextOrMin);
                return;
            }
        } catch (Exception ignored) {}

        // C) Try "Leave" button
        try {
            if (!driver.findElements(leaveButton).isEmpty()) {
                safeClickAny(leaveButton);
            }
        } catch (Exception ignored) {}
    }

    private boolean isClickable(WebElement el) {
        try {
            return el != null && el.isDisplayed() && el.isEnabled();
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

    private String safeAttr(WebElement el, String name) {
        try {
            String v = el.getAttribute(name);
            return v == null ? "" : v;
        } catch (Exception e) {
            return "";
        }
    }
}
