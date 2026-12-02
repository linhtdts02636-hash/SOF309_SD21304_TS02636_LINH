package tests;

import org.testng.annotations.Test;
import pages.RegisterPage;
import pages.TeamCreatePage;
import support.AccountFactory;
import support.BaseTest;
import support.TestConfig;

import static org.testng.Assert.assertEquals;

/**
 * Create flow for a normal user. Registration is reused only to obtain a fresh
 * authenticated session; each test owns its own account.
 */
public class CrudTest extends BaseTest {

    @Test(groups = "regression")
    public void creatingTeamWithoutNameShowsValidation() {
        registerNewUser();

        TeamCreatePage page = new TeamCreatePage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();
        page.selectPublicVisibility();
        page.clickCreate();

        assertEquals(page.waitForNameError(), "Team name is required");
    }

    @Test(groups = "regression")
    public void userCanCreateTeam() {
        registerNewUser();
        String teamName = "QA Team " + System.currentTimeMillis();

        TeamCreatePage page = new TeamCreatePage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();
        page.enterName(teamName);
        page.enterShoutout("Created by Selenium");
        page.selectPublicVisibility();
        page.clickCreate();

        waitForUrl("/frontend/pages/user/team/index.html");
    }

    private void registerNewUser() {
        AccountFactory.Account account = AccountFactory.ordinaryUser();
        RegisterPage register = new RegisterPage(waitFor());
        register.open(TestConfig.feBaseUrl());
        awaitDeps();
        register.register(account.username(), account.email(), account.password(), account.password());
        waitForUrl("/frontend/pages/user/home/index.html");
    }
}
