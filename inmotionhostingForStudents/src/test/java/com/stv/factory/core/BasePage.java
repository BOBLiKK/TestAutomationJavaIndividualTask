package com.stv.factory.core;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;
import java.util.NoSuchElementException;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Actions actions;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.actions = new Actions(driver);
    }

    protected void waitForDomReady() {
        try {
            wait.until((ExpectedCondition<Boolean>) d ->
                    "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        } catch (Exception ignored) {
        }
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected WebElement clickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    protected boolean isDisplayed(By by) {
        try {
            return driver.findElement(by).isDisplayed();
        } catch (NoSuchElementException ex) {
            return false;
        }
    }

    protected void click(By by) {
        scrollIntoView(by);
        clickable(by).click();
    }

    protected void type(By by, String text) {
        WebElement el = visible(by);
        scrollIntoView(by);
        el.clear();
        el.sendKeys(text);
    }

    protected void scrollIntoView(By by) {
        try {
            WebElement el = driver.findElement(by);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        } catch (Exception ignored) {
        }
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    protected void jsClick(By by) {
        WebElement el = visible(by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void safeClickAny(By... candidates) {
        RuntimeException last = null;
        for (By by : candidates) {
            try {
                if (driver.findElements(by).isEmpty()) continue;
                click(by);
                return;
            } catch (RuntimeException ex) {
                last = ex;
            }
        }
        if (last != null) throw last;
        throw new NoSuchElementException("None of the locators were clickable: " + Arrays.toString(candidates));
    }

    protected WebElement visibleAny(By... candidates) {
        for (By by : candidates) {
            try {
                if (!driver.findElements(by).isEmpty()) {
                    return visible(by);
                }
            } catch (Exception ignored) {
            }
        }
        throw new NoSuchElementException("None of the locators became visible: " + Arrays.toString(candidates));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String currentTitle() {
        return driver.getTitle();
    }

    protected String currentWindow() {
        return driver.getWindowHandle();
    }

    protected List<String> allWindows() {
        return new ArrayList<>(driver.getWindowHandles());
    }

    public void switchToNewestTab(String originalHandle) {
        wait.until(d -> d.getWindowHandles().size() > 1);
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(originalHandle)) {
                driver.switchTo().window(h);
            }
        }
        waitForDomReady();
    }

    public void closeCurrentTabAndSwitchBack(String originalHandle) {
        driver.close();
        driver.switchTo().window(originalHandle);
        waitForDomReady();
    }

    protected void sendEsc() {
        actions.sendKeys(Keys.ESCAPE).perform();
    }

    protected boolean switchToFirstAvailableFrame(By... frameCandidates) {
        driver.switchTo().defaultContent();
        for (By frame : frameCandidates) {
            try {
                if (!driver.findElements(frame).isEmpty()) {
                    WebElement fr = driver.findElement(frame);
                    wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(fr));
                    return true;
                }
            } catch (Exception ignored) {}
        }
        driver.switchTo().defaultContent();
        return false;
    }

    protected void backToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    protected void hardHideChatOverlays() {
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    """
                    // Hide typical chat overlays/iframes/dialogs that can block the page
                    const selectors = [
                      "iframe[title*='chat' i]",
                      "iframe[src*='chat' i]",
                      "iframe[src*='intercom' i]",
                      "iframe[src*='hubspot' i]",
                      "iframe[id*='drift' i]",
                      "iframe[name*='drift' i]",
                      "div[role='dialog']",
                      "section[role='dialog']",
                      "[class*='intercom' i]",
                      "[id*='intercom' i]",
                      "[class*='drift' i]",
                      "[id*='drift' i]",
                      "[class*='hubspot' i]",
                      "[id*='hubspot' i]"
                    ];
                    selectors.forEach(sel => {
                      document.querySelectorAll(sel).forEach(el => {
                        el.style.setProperty('display','none','important');
                        el.style.setProperty('visibility','hidden','important');
                        el.style.setProperty('opacity','0','important');
                        el.style.setProperty('pointer-events','none','important');
                      });
                    });
                    """
            );
        } catch (Exception ignored) {}
    }

    public String waitAndSwitchToNewWindow(String originalHandle) {
        wait.until(d -> d.getWindowHandles().size() > 1);

        for (String h : driver.getWindowHandles()) {
            if (!h.equals(originalHandle)) {
                driver.switchTo().window(h);
                waitForDomReady();
                return h;
            }
        }
        throw new IllegalStateException("New window handle not found.");
    }

    public void closeWindowAndReturn(String originalHandle) {
        driver.close();
        driver.switchTo().window(originalHandle);
        waitForDomReady();
    }


}
