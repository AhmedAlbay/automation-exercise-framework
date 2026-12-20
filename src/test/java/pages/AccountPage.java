package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

// Page Object for what a LOGGED-IN user sees in the header (Logout, Delete Account, "Logged in as ...")
// and for the "ACCOUNT DELETED!" page that appears after deleting the account.
public class AccountPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ---- Locators ----
    private final By logoutLink = By.xpath("//a[@href='/logout']");
    private final By loggedInAs = By.xpath("//a[contains(text(),'Logged in as')]");
    private final By deleteAccountLink = By.xpath("//a[@href='/delete_account']");
    private final By accountDeletedTitle = By.cssSelector("h2[data-qa='account-deleted']");

    public AccountPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // Waits for the "Logged in as <name>" link and returns its text
    public String getLoggedInText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(loggedInAs)).getText();
    }
    public boolean isLoggedInDisplayed() {
        return !driver.findElements(loggedInAs).isEmpty();
    }
    // Clicks Logout (a new page opens: the login page)
    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink)).click();
    }

    // Clicks Delete Account (a new page opens: ACCOUNT DELETED!)
    public void deleteAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(deleteAccountLink)).click();
    }

    // Waits for the ACCOUNT DELETED! title and returns its text
    public String getAccountDeletedTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(accountDeletedTitle)).getText();
    }
}