package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountPage;
import pages.LoginPage;
import pages.SignupPage;

public class AuthTest extends BaseTest {

    // ------------------------------------------------------------------
    // TC-04: Login with wrong credentials shows an error
    // ------------------------------------------------------------------

    @Test
    public void invalidLoginShowsError() {
        driver.get("https://automationexercise.com/login");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("Ahmed@gmail.com", "A@fsg5321");

        // The Page Object returns the text, the TEST decides pass or fail
        Assert.assertEquals(loginPage.getTextErrorMessage(), "Your email or password is incorrect!");
    }

    // ------------------------------------------------------------------
    // TC-05: Login with an email that was never registered shows an error
    // ------------------------------------------------------------------

    @Test
    public void loginWithUnregisteredEmailShowsError() {
        // Unique email, so it can never belong to an existing account
        String unregisteredEmail = "nouser" + System.currentTimeMillis() + "@gmail.com";

        driver.get("https://automationexercise.com/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(unregisteredEmail, "Test@1234");

        // Expected 1: the error message is shown (this also waits for the page to settle)
        Assert.assertEquals(loginPage.getTextErrorMessage(), "Your email or password is incorrect!");

        // Expected 2: the user is NOT logged in
        AccountPage accountPage = new AccountPage(driver);
        Assert.assertFalse(accountPage.isLoggedInDisplayed(), "The user must not be logged in");
    }

    // ------------------------------------------------------------------
    // TC-01 + TC-07: Register a new user, then delete the account
    // ------------------------------------------------------------------

    @Test
    public void registerTest() {
        driver.get("https://automationexercise.com/login");

        // The email must be unique on every run, otherwise the site answers "Email Address already exist!"
        String email = "ahmed" + System.currentTimeMillis() + "@gmail.com";
        String password = "Test@1234";

        SignupPage signupPage = new SignupPage(driver);
        signupPage.signup("Ahmed", email);
        signupPage.fillAccountInformation(password);

        // Verify the account was created, THEN press Continue (the title disappears after Continue)
        Assert.assertEquals(signupPage.getAccountCreatedTitle(), "ACCOUNT CREATED!");
        signupPage.clickContinue();

        // Delete the account (cleanup) and verify it
        AccountPage accountPage = new AccountPage(driver);
        accountPage.deleteAccount();
        Assert.assertEquals(accountPage.getAccountDeletedTitle(), "ACCOUNT DELETED!");
    }

    // ------------------------------------------------------------------
    // TC-02: Register with an email that is already registered shows an error
    // ------------------------------------------------------------------

    @Test
    public void registerWithExistingEmailShowsError() {
        String email = "ahmed" + System.currentTimeMillis() + "@gmail.com";
        String password = "Test@1234";

        // Precondition: an account with this email already exists (we are logged in after this)
        registerNewUser(email, password);

        // Log out and go back to the signup form
        AccountPage accountPage = new AccountPage(driver);
        accountPage.logout();
        driver.get("https://automationexercise.com/login");

        // Try to register again with the SAME email
        SignupPage signupPage = new SignupPage(driver);
        signupPage.signup("Ahmed", email);

        // Expected: the error message is shown and the account information form does NOT open
        Assert.assertEquals(signupPage.getExistingEmailError(), "Email Address already exist!");
        Assert.assertFalse(signupPage.isAccountInformationFormDisplayed(),
                "The account information form should not open for an existing email");

        // Cleanup: log in with the existing account and delete it
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(email, password);
        accountPage.getLoggedInText(); // waits until the login finished
        accountPage.deleteAccount();
        Assert.assertEquals(accountPage.getAccountDeletedTitle(), "ACCOUNT DELETED!");
    }

    // ------------------------------------------------------------------
    // TC-03 + TC-06: Login with a valid account, then logout
    // The test creates its own account, so it does not depend on other tests.
    // ------------------------------------------------------------------

    @Test
    public void loginAndLogoutTest() {
        // Unique email per run + a fixed password
        String email = "ahmed" + System.currentTimeMillis() + "@gmail.com";
        String password = "Test@1234";

        // 1) Test data setup: create a new account (we end up logged in)
        registerNewUser(email, password);

        // 2) TC-06 Logout: click Logout and verify we are back on the login page
        AccountPage accountPage = new AccountPage(driver);
        accountPage.logout();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[data-qa='login-email']")));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Should be back on the login page after logout");

        // 3) TC-03 Login: use the same account and verify "Logged in as ..."
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(email, password);
        Assert.assertTrue(accountPage.getLoggedInText().contains("Ahmed"), "Header should show the logged in user name");

        // 4) Cleanup: delete the account so we do not leave data on the site
        accountPage.deleteAccount();
        Assert.assertEquals(accountPage.getAccountDeletedTitle(), "ACCOUNT DELETED!");
    }

    // ------------------------------------------------------------------
    // Helper (NOT a test): registers a new user through SignupPage.
    // Starts on the login page and finishes with the user logged in.
    // ------------------------------------------------------------------

    private void registerNewUser(String email, String password) {
        driver.get("https://automationexercise.com/login");

        SignupPage signupPage = new SignupPage(driver);
        signupPage.signup("Ahmed", email);
        signupPage.fillAccountInformation(password);

        // Setup check: if the account was not created, fail here with a clear message
        Assert.assertEquals(signupPage.getAccountCreatedTitle(), "ACCOUNT CREATED!");
        signupPage.clickContinue(); // logs the user in
    }
}