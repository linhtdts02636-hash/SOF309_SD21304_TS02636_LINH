package tests;

import org.testng.annotations.Test;
import pages.AdminPuzzlePage;
import pages.LoginPage;
import support.BaseTest;
import support.TestConfig;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/** Admin dashboard and create/delete flow; delete depends on a successful create. */
public class AdminPuzzleCrudTest extends BaseTest {

    private static String createdPuzzleTitle;

    @Test(groups = "smoke")
    public void adminDashboardLoads() {
        loginAndOpenDashboard();
    }

    @Test(groups = "regression")
    public void createPuzzle() {
        AdminPuzzlePage page = loginAndOpenDashboard();

        createdPuzzleTitle = "QA Puzzle " + System.currentTimeMillis();
        page.openAddPuzzle();
        page.fillPuzzle(
                createdPuzzleTitle,
                "Automated UI test puzzle content",
                "public int solve() { return 42; }",
                "10",
                "Easy",
                "Python");
        page.clickCreate();
        page.waitForCreated(createdPuzzleTitle);
        page.closeAddPopup();

        page.openManagePuzzles();
        page.searchPuzzle(createdPuzzleTitle);
        assertTrue(page.hasPuzzle(createdPuzzleTitle), "Created puzzle should appear in manage table");
    }

    @Test(groups = "regression", dependsOnMethods = "createPuzzle")
    public void deletePuzzle() {
        assertNotNull(createdPuzzleTitle, "Create test must provide a puzzle title");
        AdminPuzzlePage page = loginAndOpenDashboard();

        page.openManagePuzzles();
        page.searchPuzzle(createdPuzzleTitle);
        assertTrue(page.hasPuzzle(createdPuzzleTitle), "Puzzle should exist before deletion");

        page.deletePuzzle(createdPuzzleTitle);
        assertFalse(page.hasPuzzle(createdPuzzleTitle), "Deleted puzzle should disappear from manage table");
    }

    private AdminPuzzlePage loginAndOpenDashboard() {
        LoginPage login = new LoginPage(waitFor());
        login.open(TestConfig.feBaseUrl());
        awaitDeps();
        login.login(TestConfig.adminEmail(), TestConfig.adminPassword());
        waitForUrl("/frontend/pages/user/home/index.html");

        AdminPuzzlePage page = new AdminPuzzlePage(waitFor());
        page.openDashboard(TestConfig.feBaseUrl());
        awaitDeps();
        page.waitForDashboard();
        return page;
    }
}
