package org.example.tests;

import com.microsoft.playwright.Locator;
import org.example.model.Credentials;
import org.example.model.TestUsers;
import org.example.pages.AccountPage;
import org.example.pages.LoginPage;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest extends BaseTest{

    @Test
    void verifyNoLoginWithInvalidPassword(){
        LoginPage loginPage = new LoginPage(page, BASE_URL);
        loginPage.open();
        Credentials invalidUser = TestUsers.incorrectPassword();
        loginPage.loginAs(invalidUser);
        assertThat(loginPage.errorAlert()).isVisible();
    }

    @Test
    void verifyNoLoginWithInvalidUsername(){
        LoginPage loginPage = new LoginPage(page, BASE_URL);
        loginPage.open();
        Credentials invalidUser = TestUsers.incorrectUsername();
        loginPage.loginAs(invalidUser);
        assertThat(loginPage.errorAlert()).isVisible();
    }

    @Test
    void verifyLoginWithValidCredentials() {
        LoginPage loginPage = new LoginPage(page, BASE_URL);
        loginPage.open();
        Credentials standardUser = TestUsers.standardUser();
        loginPage.loginAs(standardUser);
        AccountPage accountPage = new AccountPage(page, BASE_URL);
        assertThat(page).hasURL("https://practicesoftwaretesting.com/account");

        for (Locator item : accountPage.myAccountBars()) {
            assertThat(item).isVisible();
        }
    }

}
