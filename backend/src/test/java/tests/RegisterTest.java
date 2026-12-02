package tests;

import org.testng.annotations.Test;
import pages.RegisterPage;
import support.AccountFactory;
import support.BaseTest;
import support.TestConfig;

import static org.testng.Assert.assertEquals;

/** Real-browser checks for the registration page. */
public class RegisterTest extends BaseTest {

    @Test(groups = "regression")
    public void passwordMismatchShowsClientSideError() {
        AccountFactory.Account account = AccountFactory.ordinaryUser();
        RegisterPage page = new RegisterPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        // This is validated in the browser, so no backend round-trip is expected.
        page.register(account.username(), account.email(), account.password(), "Different!123456");

        assertEquals(page.waitForError(), "Passwords do not match");
    }

    @Test(groups = "regression")
    public void newUserCanRegister() {
        AccountFactory.Account account = AccountFactory.ordinaryUser();
        RegisterPage page = new RegisterPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        page.register(account.username(), account.email(), account.password(), account.password());

        waitForUrl("/frontend/pages/user/home/index.html");
    }
}
