package tests;

import org.junit.jupiter.api.Test;
import pages.AdminPuzzlePage;
import pages.LoginPage;
import support.BaseUiTest;
import support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Admin create/delete flow; the puzzle is removed again to keep data clean. */
class AdminPuzzleCrudTest extends BaseUiTest {

    @Test
    void adminCanCreateAndDeletePuzzle() {
        LoginPage login = new LoginPage(waitFor());
        login.open(TestConfig.feBaseUrl());
        awaitDeps();
        login.login(TestConfig.adminEmail(), TestConfig.adminPassword());
        waitForUrl("/frontend/pages/user/home/index.html");

        AdminPuzzlePage page = new AdminPuzzlePage(waitFor());
        page.openDashboard(TestConfig.feBaseUrl());
        awaitDeps();
        page.waitForDashboard();

        String title = "QA Puzzle " + System.currentTimeMillis();
        page.openAddPuzzle();
        page.fillPuzzle(
                title,
                "Automated UI test puzzle content",
                "public int solve() { return 42; }",
                "10",
                "Easy",
                "Python");
        page.clickCreate();
        page.waitForCreated(title);
        page.closeAddPopup();

        page.openManagePuzzles();
        page.searchPuzzle(title);
        assertTrue(page.hasPuzzle(title), "Created puzzle should appear in manage table");

        page.deletePuzzle(title);
        assertFalse(page.hasPuzzle(title), "Deleted puzzle should disappear from manage table");
    }
}
