package com.stv.factory.factorypages;

import com.stv.factory.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

public class ChatWidget extends BasePage {

    private final By[] chatFrames = new By[]{
            By.cssSelector("iframe[title*='chat' i]"),
            By.cssSelector("iframe[src*='chat' i]"),
            By.cssSelector("iframe[src*='intercom' i]"),
            By.cssSelector("iframe[src*='hubspot' i]"),
            By.cssSelector("iframe[id*='drift' i]"),
            By.cssSelector("iframe[name*='drift' i]")
    };

    private final By closeByAria = By.cssSelector("[aria-label='Close'], [aria-label*='close' i]");
    private final By closeByTextOrMin = By.xpath(
            "//*[self::button or self::a]" +
                    "[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'close') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'minimize') " +
                    "or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'dismiss')]"
    );

    private final By leaveButton = By.xpath("//*[self::button or self::a][contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'leave')]");

    public ChatWidget(WebDriver driver) {
        super(driver);
    }

    public void waitOpened() {
               wait.withTimeout(Duration.ofSeconds(15)).until(d ->
                !d.findElements(By.cssSelector("iframe[title*='chat' i],iframe[src*='chat' i],div[role='dialog'],section[role='dialog']")).isEmpty()
        );
    }

    public void closeHard() {
        // 1) Try in default content
        tryClickCloseInCurrentContext();

        // 2) Try in all frames (best-effort)
        for (By fr : chatFrames) {
            try {
                if (!driver.findElements(fr).isEmpty()) {
                    driver.switchTo().frame(driver.findElement(fr));
                    tryClickCloseInCurrentContext();
                    driver.switchTo().defaultContent();
                }
            } catch (Exception ignored) {
                driver.switchTo().defaultContent();
            }
        }

        // 3) ESC spam (often works)
        try {
            actions.sendKeys(Keys.ESCAPE).perform();
            actions.sendKeys(Keys.ESCAPE).perform();
        } catch (Exception ignored) {}
        hardHideChatOverlays();
    }

    private void tryClickCloseInCurrentContext() {
        try {
            if (!driver.findElements(closeByAria).isEmpty()) {
                safeClickAny(closeByAria);
            }
        } catch (Exception ignored) {}

        try {
            if (!driver.findElements(closeByTextOrMin).isEmpty()) {
                safeClickAny(closeByTextOrMin);
            }
        } catch (Exception ignored) {}

        try {
            if (!driver.findElements(leaveButton).isEmpty()) {
                safeClickAny(leaveButton);
            }
        } catch (Exception ignored) {}
    }
}
