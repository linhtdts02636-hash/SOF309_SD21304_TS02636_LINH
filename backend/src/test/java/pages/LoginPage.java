package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Login page of the guest area. */
public class LoginPage {

    private final WebDriverWait wait;
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By submitButton = By.cssSelector("#loginForm button[type='submit']");
    private final By errorMessage = By.id("loginError");

    public LoginPage(WebDriverWait wait) {
        this.wait = wait;
    }

    public void open(String baseUrl) {
        wait.until(d -> {
            d.get(baseUrl + "/frontend/pages/guest/auth/login.html");
            return true;
        });
    }

    public boolean isAtLogin() {
        try {
            wait.until(d -> !d.findElements(emailInput).isEmpty()
                    && !d.findElements(passwordInput).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void login(String email, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput)).sendKeys(email);
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput)).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public void waitForError() {
        // The page reveals the element before filling its text, so require non-blank text.
        wait.until(d -> {
            org.openqa.selenium.WebElement error = d.findElement(errorMessage);
            return error.isDisplayed() && !error.getText().isBlank();
        });
    }

    public String getErrorMessage() {
        waitForError();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText().trim();
    }
}
