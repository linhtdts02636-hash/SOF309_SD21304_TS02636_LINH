package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Admin dashboard: puzzle creation and management flows. */
public class AdminPuzzlePage {

    private final WebDriverWait wait;
    private final By addPuzzleButton = By.id("btn-add-puzzle");
    private final By addPopup = By.id("add-puzzle-popup");
    private final By titleInput = By.id("puzzle-title");
    private final By contentInput = By.id("puzzle-content");
    private final By functionInput = By.id("puzzle-function");
    private final By scoreInput = By.id("puzzle-score");
    private final By difficultySelect = By.id("puzzle-difficulty");
    private final By languageSelect = By.id("puzzle-language");
    private final By saveButton = By.id("puzzle-save-btn");
    private final By testcaseTab = By.id("tab-testcases");
    private final By testcasePuzzleName = By.id("tc-puzzle-name");
    private final By doneButton = By.id("tc-done-btn");
    private final By managePuzzlesButton = By.id("btn-manage-puzzles");
    private final By searchInput = By.id("pt-input-manage-puzzles-table");

    public AdminPuzzlePage(WebDriverWait wait) {
        this.wait = wait;
    }

    public void openDashboard(String baseUrl) {
        wait.until(d -> {
            d.get(baseUrl + "/frontend/pages/admin/dashboard/index.html");
            return true;
        });
    }

    /**
     * Fails fast when the account has no admin role. The maintenance label is
     * only written after the auth check and data load, just before the action
     * buttons receive their click handlers, so it is a safe readiness marker.
     */
    public void waitForDashboard() {
        wait.until(d -> {
            if (d.getCurrentUrl().contains("/frontend/pages/user/home/index.html")) {
                throw new IllegalStateException(
                        "Account is not an admin (redirected to user home). Check user_isadmin in the database.");
            }
            Object display = ((org.openqa.selenium.JavascriptExecutor) d)
                    .executeScript("return document.body.style.display;");
            if ("none".equals(display)) {
                return false;
            }
            // CSS uppercases this label, so compare case-insensitively.
            return d.findElement(By.id("btn-maintenance")).getText()
                    .toLowerCase().contains("maintenance:");
        });
    }

    public void openAddPuzzle() {
        // Cards use scroll-reveal; scrolling into view makes the button visible.
        scrollTo(addPuzzleButton);
        wait.until(ExpectedConditions.elementToBeClickable(addPuzzleButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(addPopup));
    }

    public void fillPuzzle(String title, String content, String function,
                           String score, String difficulty, String language) {
        type(titleInput, title);
        type(contentInput, content);
        type(functionInput, function);
        type(scoreInput, score);
        selectByValue(difficultySelect, difficulty);
        // Language options are loaded asynchronously and use database ids as
        // values, so wait for them and select by the visible language name.
        wait.until(d -> new Select(d.findElement(languageSelect)).getOptions().size() > 1);
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(languageSelect)))
                .selectByVisibleText(language);
    }

    public void clickCreate() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
    }

    /** Waits until the created puzzle is active and visible in the testcase tab. */
    public void waitForCreated(String title) {
        wait.until(d -> {
            WebElement error = d.findElement(By.id("puzzle-title-error"));
            if (error.isDisplayed() && !error.getText().isBlank()) {
                throw new IllegalStateException("Create puzzle failed: " + error.getText().trim());
            }
            return d.findElement(testcaseTab).isEnabled()
                    && title.equals(d.findElement(testcasePuzzleName).getText().trim());
        });
    }

    public void closeAddPopup() {
        wait.until(ExpectedConditions.elementToBeClickable(doneButton)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(addPopup));
    }

    public void openManagePuzzles() {
        scrollTo(managePuzzlesButton);
        wait.until(ExpectedConditions.elementToBeClickable(managePuzzlesButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("manage-puzzles-table")));
        waitForManageTableLoaded();
    }

    /**
     * The popup starts an asynchronous first fetch. Searching before it finishes
     * lets the initial response overwrite the filtered table, so wait for the
     * first render (rows or empty state) before typing a search term.
     */
    private void waitForManageTableLoaded() {
        wait.until(d -> {
            WebElement list = d.findElement(By.id("pt-list-manage-puzzles-table"));
            boolean loading = !d.findElements(By.id("spinner-pt-list-manage-puzzles-table")).isEmpty();
            boolean rendered = !list.findElements(By.cssSelector(".pt-row, .pt-empty")).isEmpty();
            return !loading && rendered;
        });
    }

    /** The table only renders rows after its first fetch and after each search. */
    public void searchPuzzle(String title) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(title);
        input.sendKeys(org.openqa.selenium.Keys.ENTER);
    }

    public boolean hasPuzzle(String title) {
        try {
            wait.until(d -> !d.findElements(rowActions(title)).isEmpty());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void deletePuzzle(String title) {
        WebElement actions = wait.until(ExpectedConditions.presenceOfElementLocated(rowActions(title)));
        actions.findElement(By.cssSelector(".pt-row-menu-btn")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                actions.findElement(By.cssSelector(".pt-row-dropdown-item[data-action='delete']")))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("confirm-popup")));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#confirm-popup .custom-btn.btn-danger"))).click();
        wait.until(d -> d.findElements(rowActions(title)).isEmpty());
    }

    private void scrollTo(By locator) {
        wait.until(d -> {
            WebElement element = d.findElement(locator);
            ((JavascriptExecutor) d).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
            return true;
        });
    }

    private By rowActions(String title) {
        return By.cssSelector(".pt-row-actions[data-title='" + title + "']");
    }

    private void type(By locator, String value) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).clear();
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).sendKeys(value);
    }

    private void selectByValue(By locator, String value) {
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(locator))).selectByValue(value);
    }
}
