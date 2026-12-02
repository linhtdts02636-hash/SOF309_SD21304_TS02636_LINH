package tests;

import org.junit.jupiter.api.Test;
import pages.RegisterPage;
import support.AccountFactory;
import support.BaseUiTest;
import support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Real-browser checks for the registration page. */
class RegisterTest extends BaseUiTest {

    @Test
    void passwordMismatchShowsClientSideError() {
        AccountFactory.Account account = AccountFactory.ordinaryUser();
        RegisterPage page = new RegisterPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        // This is validated in the browser, so no backend round-trip is expected.
        page.register(account.username(), account.email(), account.password(), "Different!123456");

        assertEquals("Passwords do not match", page.waitForError());
    }

    @Test
    void newUserCanRegister() {
        AccountFactory.Account account = AccountFactory.ordinaryUser();
        RegisterPage page = new RegisterPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        page.register(account.username(), account.email(), account.password(), account.password());

        waitForUrl("/frontend/pages/user/home/index.html");
    }
}
