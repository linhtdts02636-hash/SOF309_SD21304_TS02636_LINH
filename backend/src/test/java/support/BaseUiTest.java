package support;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Duration;

/**
 * Base class for UI tests. It skips the test when the local application is not
 * running so that the suite does not fail for an environmental reason.
 */
public abstract class BaseUiTest {

    protected WebDriver driver;

    @BeforeEach
    void setUpUiTest() {
        Assumptions.assumeTrue(frontendReachable(),
                "Frontend is not reachable at " + TestConfig.feBaseUrl() + " - skipping UI test");
        Assumptions.assumeTrue(backendReachable(),
                "Backend is not reachable at " + TestConfig.beBaseUrl() + " - skipping UI test");
        driver = DriverFactory.create();
    }

    @AfterEach
    void tearDownUiTest() {
        if (driver != null) {
            driver.quit();
        }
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
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);
            connection.setRequestMethod("GET");
            int code = connection.getResponseCode();
            connection.disconnect();
            return code >= 200 && code < 400;
        } catch (Exception e) {
            return false;
        }
    }
}
