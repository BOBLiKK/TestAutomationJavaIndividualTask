package com.stv.factory.factorytests;

import com.stv.factory.core.BaseFactoryTest;
import com.stv.factory.factorypages.*;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class FullUserFlowTest extends BaseFactoryTest {

    @Test
    public void tc_full_user_flow_inmotionhosting() {

        HomePage home = new HomePage(driver).open();
        String mainHandle = driver.getWindowHandle();

        // ========= 1) Contact Us -> Chat Now -> opens NEW tab/window =========
        home.clickContactUs()
                .selectChatNowFromContactMenu();

        // switch to chat tab
        home.waitAndSwitchToNewWindow(mainHandle);

        // verify chat page opened
        Assert.assertTrue(
                driver.getTitle().toLowerCase().contains("live chat")
                        || driver.getCurrentUrl().toLowerCase().contains("/chat/"),
                "Chat page should be opened in new tab/window"
        );

        // verify header "Chat with Sales"
        By chatWithSalesHeader = By.xpath(
                "//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with sales')]"
        );
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(chatWithSalesHeader));

        // close chat tab and back to main
        home.closeWindowAndReturn(mainHandle);

        // ========= 2) Scroll down -> Chat with us CTA =========
        home.scrollDownToChatWithUs()
                .clickChatWithUsCta();

        // In many cases this also opens NEW tab/window
        if (driver.getWindowHandles().size() > 1) {
            home.waitAndSwitchToNewWindow(mainHandle);

            Assert.assertTrue(
                    driver.getTitle().toLowerCase().contains("live chat")
                            || driver.getCurrentUrl().toLowerCase().contains("/chat/"),
                    "Chat page (from CTA) should be opened in new tab/window"
            );

            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(chatWithSalesHeader));

            home.closeWindowAndReturn(mainHandle);
        } else {
            // fallback: if it opens as widget on the same page (rare)
            ChatWidget chat = home.chatWidget();
            chat.waitOpened();
            chat.closeHard();
        }

        // ========= 3) Go up -> Login -> verify login page opened in same tab =========
        home.scrollToTop();
        LoginPage login = home.clickLoginTop();
        login.assertOpened();
        Assert.assertEquals(driver.getWindowHandle(), mainHandle, "Login must open in the same tab.");

        // ========= 4) Return to main page (stable) =========
        home = login.returnHome();
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Should be back on main site.");

        // ========= 5) Visit Our Support Center -> open in second tab (stable hard method) =========
        home.openSupportCenterInNewTabHard();

        SupportCenterPage support = new SupportCenterPage(driver);
        support.assertOpenedInNewTab();
        Assert.assertNotEquals(driver.getWindowHandle(), mainHandle, "Support Center must open in a new tab.");

        // close support tab and return
        home.closeWindowAndReturn(mainHandle);
        Assert.assertEquals(driver.getWindowHandle(), mainHandle, "Should be back to the first tab.");

        // ensure home
        home.open(); // direct
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.inmotionhosting.com"), "Main page should be opened.");

        // ========= 6) Footer -> News -> verify Press/Media page =========
        PressMediaPage press = home.clickNewsInFooter();
        press.assertOpened();

        // ========= 7) Press “Login” -> verify login page same tab =========
        home = new HomePage(driver);
        LoginPage login2 = home.clickLoginTop();
        login2.assertOpened();
        Assert.assertEquals(driver.getWindowHandle(), mainHandle, "Login from Press/Media should open in same tab.");

        // ========= 8) Return to main page =========
        home = login2.returnHome();
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Should return to main page.");

        // ========= 9) Domain search: type engl -> Go -> select any available plan =========
        home.scrollToBottom();
        home.domainType("engl");
        DomainSearchPage domainResults = home.domainGo();
        BasketPage basket = domainResults.selectAnyAvailablePlan();

        // ========= 10) Verify basket has at least one item =========
        basket = new BasketPage(driver);
        basket.assertBasketHasAtLeastOneItem();

// ========= 11) Open basket -> remove item -> verify empty =========
        basket.openBasket()
                .removeDomainRegistrationInstance()
                .assertBasketEmpty();

        // ========= 12) Return to main page =========
        basket.returnHomeViaLogo();
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Final step: back on main page.");
    }
}
