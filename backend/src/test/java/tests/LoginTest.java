package tests;

import org.junit.jupiter.api.Test;
import pages.LoginPage;
import support.BaseUiTest;
import support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Real-browser checks for the login page. */
class LoginTest extends BaseUiTest {

    @Test
    void adminCanLogin() {
        LoginPage page = new LoginPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();
        assertTrue(page.isAtLogin());

        page.login(TestConfig.adminEmail(), TestConfig.adminPassword());

        waitForUrl("/frontend/pages/user/home/index.html");
    }

    @Test
    void wrongPasswordShowsError() {
        LoginPage page = new LoginPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        page.login(TestConfig.adminEmail(), "DefinitelyWrong!123");

        assertEquals("Wrong email or password", page.getErrorMessage());
    }
}
