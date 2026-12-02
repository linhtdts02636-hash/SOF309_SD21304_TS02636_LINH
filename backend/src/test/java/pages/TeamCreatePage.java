package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Team creation page used as the normal-user create/read target. */
public class TeamCreatePage {

    private final WebDriverWait wait;
    private final By nameInput = By.id("create-team-name");
    private final By shoutoutInput = By.id("create-team-shoutout");
    private final By publicVisibility = By.cssSelector(".visibility-card[data-type='public']");
    private final By createButton = By.id("create-btn");
    private final By nameError = By.id("create-team-name-error");

    public TeamCreatePage(WebDriverWait wait) {
        this.wait = wait;
    }

    public void open(String baseUrl) {
        wait.until(d -> {
            d.get(baseUrl + "/frontend/pages/user/team-create/index.html");
            return true;
        });
    }

    public void enterName(String name) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).sendKeys(name);
    }

    public void enterShoutout(String shoutout) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(shoutoutInput)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(shoutoutInput)).sendKeys(shoutout);
    }

    public void selectPublicVisibility() {
        wait.until(ExpectedConditions.elementToBeClickable(publicVisibility)).click();
    }

    public void clickCreate() {
        wait.until(ExpectedConditions.elementToBeClickable(createButton)).click();
    }

    public String waitForNameError() {
        // Wait for text, not just visibility, to avoid reading an empty message.
        wait.until(d -> {
            org.openqa.selenium.WebElement error = d.findElement(nameError);
            return error.isDisplayed() && !error.getText().isBlank();
        });
        return wait.until(ExpectedConditions.visibilityOfElementLocated(nameError)).getText().trim();
    }
}
