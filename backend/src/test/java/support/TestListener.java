package support;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Saves a screenshot for every failed TestNG test. */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            System.err.println("[TestListener] No driver available for " + result.getName());
            return;
        }

        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path directory = Paths.get(TestConfig.screenshotDir());
            Files.createDirectories(directory);

            String className = result.getTestClass().getRealClass().getSimpleName();
            String fileName = className + "_" + result.getName() + "_" + System.currentTimeMillis() + ".png";
            Path destination = directory.resolve(fileName);
            Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[TestListener] Screenshot saved: " + destination.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("[TestListener] Could not save screenshot: " + e.getMessage());
        }
    }
}
