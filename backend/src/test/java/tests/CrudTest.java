package tests;

import org.junit.jupiter.api.Test;
import pages.RegisterPage;
import pages.TeamCreatePage;
import support.AccountFactory;
import support.BaseUiTest;
import support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Create flow for a normal user. Registration is reused only to obtain a fresh
 * authenticated session; each test owns its own account.
 */
class CrudTest extends BaseUiTest {

    @Test
    void creatingTeamWithoutNameShowsValidation() {
        registerNewUser();

        TeamCreatePage page = new TeamCreatePage(waitFor());
        page.open(TestConfig.feBaseUrl());
        awaitDeps();
        page.selectPublicVisibility();
        page.clickCreate();

        assertEquals("Team name is required", page.waitForNameError());
    }

    @Test
    void userCanCreateTeam() {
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
