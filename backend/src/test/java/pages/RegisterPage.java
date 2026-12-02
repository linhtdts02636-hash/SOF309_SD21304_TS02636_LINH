package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Registration page of the guest area. */
public class RegisterPage {

    private final WebDriverWait wait;
    private final By usernameInput = By.id("regUsername");
    private final By emailInput = By.id("regEmail");
    private final By passwordInput = By.id("regPassword");
    private final By confirmInput = By.id("regConfirm");
    private final By submitButton = By.cssSelector("#registerForm button[type='submit']");
    private final By errorMessage = By.id("registerError");

    public RegisterPage(WebDriverWait wait) {
        this.wait = wait;
    }

    public void open(String baseUrl) {
        wait.until(d -> {
            d.get(baseUrl + "/frontend/pages/guest/auth/register.html");
            return true;
        });
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(usernameInput, username);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmInput, confirmPassword);
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public String waitForError() {
        // Text is written after the element is shown, so wait for non-blank content.
        wait.until(d -> {
            org.openqa.selenium.WebElement error = d.findElement(errorMessage);
            return error.isDisplayed() && !error.getText().isBlank();
        });
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText().trim();
    }

    private void type(By locator, String value) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).sendKeys(value);
    }
}
