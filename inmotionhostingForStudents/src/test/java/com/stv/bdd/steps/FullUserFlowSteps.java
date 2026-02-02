package com.stv.bdd.steps;

import com.stv.bdd.hooks.Hooks;
import com.stv.factory.factorypages.*;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;

import java.time.Duration;

public class FullUserFlowSteps {

    private WebDriver driver() {
        WebDriver d = Hooks.getDriver();
        if (d == null) throw new IllegalStateException("WebDriver is null. Hooks @Before did not run or glue is wrong.");
        return d;
    }

    private HomePage home;
    private LoginPage login;
    private DomainSearchPage domainSearch;
    private BasketPage basket;

    private String mainHandle;

    private final By chatWithSalesHeader = By.xpath(
            "//*[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'chat with sales')]"
    );

    @Given("user opens InMotionHosting home page")
    public void userOpensHomePage() {
        home = new HomePage(driver()).open();
        mainHandle = driver().getWindowHandle();

        Assert.assertTrue(
                driver().getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Home page should be opened"
        );
    }

    @When("user opens Live Chat from Contact Us and verifies it")
    public void userOpensChatFromContactUs() {
        home.clickContactUs().selectChatNowFromContactMenu();
        home.waitAndSwitchToNewWindow(mainHandle);

        Assert.assertTrue(
                driver().getTitle().toLowerCase().contains("live chat")
                        || driver().getCurrentUrl().toLowerCase().contains("/chat/"),
                "Chat page should be opened in new tab/window"
        );

        new WebDriverWait(driver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(chatWithSalesHeader));

        home.closeWindowAndReturn(mainHandle);
    }

    @When("user opens Live Chat from {string} section and verifies it")
    public void userOpensChatFromChatWithUsSection(String sectionName) {
        home.scrollDownToChatWithUs().clickChatWithUsCta();

        if (driver().getWindowHandles().size() > 1) {
            home.waitAndSwitchToNewWindow(mainHandle);

            Assert.assertTrue(
                    driver().getTitle().toLowerCase().contains("live chat")
                            || driver().getCurrentUrl().toLowerCase().contains("/chat/"),
                    "Chat page (from CTA) should be opened in new tab/window"
            );

            new WebDriverWait(driver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(chatWithSalesHeader));

            home.closeWindowAndReturn(mainHandle);
        } else {
            ChatWidget chat = home.chatWidget();
            chat.waitOpened();
            chat.closeHard();
        }
    }

    @When("user opens Login page from header and verifies it is in the same tab")
    public void userOpensLoginFromHeader() {
        home.scrollToTop();
        login = home.clickLoginTop();
        login.assertOpened();

        Assert.assertEquals(
                driver().getWindowHandle(),
                mainHandle,
                "Login must open in the same tab."
        );
    }

    @When("user opens Support Center in a new tab and verifies it")
    public void userOpensSupportCenterInNewTab() {
        home = login.returnHome();

        Assert.assertTrue(
                driver().getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Should be back on main site."
        );

        home.openSupportCenterInNewTabHard();

        SupportCenterPage support = new SupportCenterPage(driver());
        support.assertOpenedInNewTab();

        Assert.assertNotEquals(
                driver().getWindowHandle(),
                mainHandle,
                "Support Center must open in a new tab."
        );

        home.closeWindowAndReturn(mainHandle);

        Assert.assertEquals(
                driver().getWindowHandle(),
                mainHandle,
                "Should be back to the first tab."
        );
    }

    @When("user opens News from footer and verifies Press\\/Media page")
    public void userOpensNewsFromFooter() {
        home.open();
        PressMediaPage press = home.clickNewsInFooter();
        press.assertOpened();
    }

    @When("user returns to home page")
    public void userReturnsToHomePage() {
        home.open();
        Assert.assertTrue(
                driver().getCurrentUrl().startsWith("https://www.inmotionhosting.com"),
                "Should return to main page."
        );
    }

    @When("user searches for a domain {string} and selects any available plan")
    public void userSearchesDomainAndSelectsPlan(String query) {
        home.scrollToBottom();
        home.domainType(query);
        domainSearch = home.domainGo();
        basket = domainSearch.selectAnyAvailablePlan();
    }

    @Then("basket icon is visible and basket has at least one item")
    public void basketIconVisibleAndHasItem() {
        basket = new BasketPage(driver());
        basket.assertBasketHasAtLeastOneItem();
    }

    @When("user opens basket and removes the domain registration item")
    public void userOpensBasketAndRemovesItem() {
        home.openBasketFromHeader().removeDomainRegistrationInstance();
    }

    @Then("basket should be empty")
    public void basketShouldBeEmpty() {
        basket.assertBasketEmpty();
    }
}
