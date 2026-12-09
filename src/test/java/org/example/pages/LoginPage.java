package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.example.model.Credentials;

public class LoginPage {

    private static final String PATH = "/auth/login";
    private final Page page;
    private final String baseUrl;

    private final Locator emailAddressField;
    private final Locator passwordField;
    private final Locator loginButton;
    private final Locator errorAlert;


    public LoginPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;

        this.emailAddressField = page.getByTestId("email");
        this.passwordField = page.getByTestId("password");
        this.loginButton = page.getByTestId("login-submit");
        this.errorAlert = page.getByTestId("login-error");
    }

    public void open() {
        page.navigate(baseUrl + PATH);
    }

    public void loginAs(Credentials credentials) {
        emailAddressField.fill(credentials.email());
        passwordField.fill(credentials.password());
        loginButton.click();
    }

    public Locator errorAlert() {
        return errorAlert;
    }
}
