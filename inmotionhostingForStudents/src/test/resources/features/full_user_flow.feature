Feature: Full user flow on InMotionHosting

  Scenario: Full user flow - happy path
    Given user opens InMotionHosting home page
    When user opens Live Chat from Contact Us and verifies it
    And user opens Live Chat from "Chat with us" section and verifies it
    And user opens Login page from header and verifies it is in the same tab
    And user opens Support Center in a new tab and verifies it
    And user opens News from footer and verifies Press/Media page
    And user returns to home page
    And user searches for a domain "engl" and selects any available plan
    Then basket icon is visible and basket has at least one item
    When user opens basket and removes the domain registration item
    Then basket should be empty
