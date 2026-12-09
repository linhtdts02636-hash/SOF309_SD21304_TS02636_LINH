package support;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;

/**
 * TestNG lifecycle for UI tests. The local application must be running;
 * otherwise the test is skipped instead of failing for an environmental reason.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUpUiTest() {
        if (!frontendReachable()) {
            throw new SkipException("Frontend is not reachable at " + TestConfig.feBaseUrl());
        }
        if (!backendReachable()) {
            throw new SkipException("Backend is not reachable at " + TestConfig.beBaseUrl());
        }
        driver = DriverFactory.create();
        DriverManager.setDriver(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownUiTest() {
        DriverManager.quitDriver();
        driver = null;
    }

    protected WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(TestConfig.waitTimeout()));
    }

    protected WebElement visible(By locator) {
        return waitFor().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void waitForUrl(String fragment) {
        waitFor().until(ExpectedConditions.urlContains(fragment));
    }

    /**
     * The site injects Firebase and the auth/API scripts at runtime. Waiting for
     * these symbols prevents submitting a form before its handler has its deps.
     */
    protected void awaitDeps() {
        waitFor().until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return typeof window.getMe === 'function' && typeof window.apiGet === 'function';")));
    }

    private boolean frontendReachable() {
        return httpOk(TestConfig.feBaseUrl() + "/frontend/pages/guest/auth/login.html");
    }

    private boolean backendReachable() {
        return httpOk(TestConfig.beBaseUrl() + "/maintenance");
    }

    private boolean httpOk(String url) {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestMethod("GET");
                int code = connection.getResponseCode();
                connection.disconnect();
                if (code >= 200 && code < 400) {
                    return true;
                }
            } catch (Exception e) {
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }
}
