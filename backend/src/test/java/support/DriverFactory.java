package support;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/** Creates a Chrome session with predictable behaviour for UI tests. */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        // Use the real page load strategy so waits see fully rendered DOM.
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,900");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        // The site uses CSS smooth scrolling; disable it so Selenium's
        // scroll-into-view and click happen in the same frame.
        options.addArguments("--disable-smooth-scrolling");
        if (TestConfig.isCi()) {
            // Headless only in CI; local runs stay visible for debugging.
            options.addArguments("--headless=new");
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        // No implicit wait: page objects rely solely on explicit WebDriverWait.
        return driver;
    }
}
