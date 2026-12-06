package base;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BaseTest {

    // The browser itself. One new instance is created before every test.
    protected WebDriver driver;

    // Smart wait: polls the page until a condition is true (max 30 seconds).
    protected WebDriverWait wait;

    // true  -> browser stays open after the test (useful while learning/debugging)
    // false -> browser closes after every test (REQUIRED before commit / CI)
    protected boolean keepBrowserOpen = false;

    @BeforeMethod
    public void setUp() {
        // Runs before EVERY @Test: open a fresh Chrome so tests stay independent.
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        blockAds();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        // Runs after EVERY @Test (even if the test failed).
        // TestNG passes the result, so we can react to a failure BEFORE closing the browser.
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            saveScreenshot(result.getName());
        }
        if (!keepBrowserOpen && driver != null) {
            driver.quit();
        }
    }

    // The site shows Google ads (iframes) that sometimes cover buttons and cause
    // ElementClickInterceptedException. We ask Chrome (through the DevTools protocol)
    // not to load requests that go to the ad networks, so the ads never appear.
    private void blockAds() {
        ChromeDriver chrome = (ChromeDriver) driver;

        chrome.executeCdpCommand("Network.enable", new HashMap<>());

        Map<String, Object> params = new HashMap<>();
        params.put("urls", List.of(
                "*googlesyndication.com*",
                "*doubleclick.net*",
                "*googleadservices.com*",
                "*adsbygoogle*"));
        chrome.executeCdpCommand("Network.setBlockedURLs", params);
    }

    // Saves a screenshot of the page at the moment of the failure to the "screenshots" folder
    // (already in .gitignore) and prints where it is, together with the current URL.
    // The println is temporary: it is replaced by real logging later (SCRUM-50).
    private void saveScreenshot(String testName) {
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path folder = Paths.get("screenshots");
            Files.createDirectories(folder);
            Path file = folder.resolve(testName + "_" + System.currentTimeMillis() + ".png");
            Files.write(file, bytes);
            System.out.println("Screenshot saved: " + file.toAbsolutePath() + " | URL: " + driver.getCurrentUrl());
        } catch (Exception e) {
            // A problem while taking the screenshot must never hide the real test failure
            System.out.println("Could not save screenshot: " + e.getMessage());
        }
    }
}