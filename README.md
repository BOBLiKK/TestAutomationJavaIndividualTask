# InMotion Hosting UI Automation Test

This project contains an automated UI test for  
https://www.inmotionhosting.com

The test is implemented using **Java**, **Selenium WebDriver**, **TestNG**, and the **Page Object Model** pattern.

## Test Description

The automated test covers a full user flow on the website:

- Opening the main page
- Using Contact Us → Chat Now (new tab handling)
- Using Chat with Us CTA
- Navigating to Login page (same tab)
- Opening Support Center in a new tab
- Opening News (Press / Media) page from footer
- Searching for a domain
- Selecting an available domain plan
- Verifying that the item is added to the basket
- Removing the item from the basket and verifying it is empty
- Returning to the main page

The test handles multiple tabs/windows and dynamic elements.

## Technologies Used

- Java 21
- Selenium WebDriver
- TestNG
- Maven
- ChromeDriver

## How to Run

Run with Maven:
```bash
mvn test
Or run FullUserFlowTest directly from the IDE
