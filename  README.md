# Automation Exercise Framework

UI test automation framework for [automationexercise.com](https://automationexercise.com), built with **Java, Selenium WebDriver, TestNG and Maven** using the **Page Object Model**.

> Status: **in progress**. The framework is being built in stages; the checklist below shows what is done and what is planned.

## Tech stack

- Java 17+ (developed on JDK 21)
- Selenium WebDriver 4.25
- TestNG 7.10
- Maven
- Git / GitHub, Jira for test scenario tracking

## Project structure

```
src/test/java
├── base
│   └── BaseTest.java        # driver setup / teardown (inherited by all tests)
├── pages
│   ├── LoginPage.java       # login form
│   ├── SignupPage.java      # registration flow
│   └── AccountPage.java     # logged-in header actions, account deletion
└── tests
    └── AuthTest.java        # authentication scenarios
```

Design notes:

- **Inheritance**: every test class extends `BaseTest` to get a fresh browser per test.
- **Composition**: tests create and use page objects; locators live only in the page classes.
- **Assertions stay in the tests**; page objects only perform actions and return data.
- **Independent tests**: each test creates its own user (unique email) and deletes it at the end.
- **Explicit waits** (`WebDriverWait`) instead of `Thread.sleep`.

## Covered scenarios

| ID | Scenario | Status |
|---|---|---|
| TC-01 | Register a new user | Done |
| TC-03 | Login with valid credentials | Done |
| TC-04 | Login with wrong password | Done |
| TC-06 | Logout | Done |
| TC-07 | Delete account | Done |

The full scenario list (36 UI and API scenarios) is tracked in Jira.

## How to run

Requirements: JDK 17+, Maven, Google Chrome.

```bash
git clone https://github.com/AhmedAlbay/automation-exercise-framework.git
cd automation-exercise-framework
mvn test
```

You can also run `AuthTest` directly from IntelliJ IDEA.

## Known issue

The site shows full-screen Google ads at random, which can cover page elements. Account deletion therefore navigates directly to `/delete_account` instead of clicking the header link.

## Roadmap

- [x] Maven project, Selenium and TestNG setup
- [x] Authentication tests (register, login, logout, delete)
- [x] Page Object Model (`BaseTest`, `LoginPage`, `SignupPage`, `AccountPage`)
- [ ] More scenarios: products, cart, checkout, contact us
- [ ] TestNG suite file, data providers, groups
- [ ] Screenshot on failure, logging, reporting (Allure)
- [ ] API tests with RestAssured
- [ ] CI with GitHub Actions (headless mode)