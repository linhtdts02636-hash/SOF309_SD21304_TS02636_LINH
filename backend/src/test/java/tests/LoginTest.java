package tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;
import support.BaseTest;
import support.TestConfig;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Real-browser checks for the login page. */
public class LoginTest extends BaseTest {

    @DataProvider(name = "validLogins")
    public Object[][] validLogins() {
        return new Object[][] {
                {TestConfig.adminEmail(), TestConfig.adminPassword()}
        };
    }

    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return new Object[][] {
                {TestConfig.adminEmail(), "DefinitelyWrong!123"},
                {"missing." + System.currentTimeMillis() + "@example.com", "Whatever!123"}
        };
    }

    @Test(dataProvider = "validLogins", groups = "smoke")
    public void adminCanLogin(String email, String password) {
        LoginPage page = new LoginPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();
        assertTrue(page.isAtLogin());

        page.login(email, password);

        waitForUrl("/frontend/pages/user/home/index.html");
    }

    @Test(dataProvider = "invalidLogins", groups = "regression")
    public void wrongCredentialsShowError(String email, String password) {
        LoginPage page = new LoginPage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();

        page.login(email, password);

        assertEquals(page.getErrorMessage(), "Wrong email or password");
    }
}
