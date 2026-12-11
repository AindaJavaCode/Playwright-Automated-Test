package org.example.tests;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.example.model.Credentials;
import org.example.pages.LoginPage;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import static org.example.model.TestUsers.required;

//Any class that requires a logged-in user will extend this class
public abstract class AuthenticatedTest extends BaseTest {

    // Holds a live token, so keep it out of version control (target/ usually is)
    private static final Path STATE = Paths.get("target/auth/user.json");

    // Log in again shortly before a 5 minute token expires
    private static final Duration MAX_SESSION_AGE = Duration.ofMinutes(4);

    // Static, so it is shared by every subclass in the same test run
    private static Instant loggedInAt;

    @Override
    protected Browser.NewContextOptions contextOptions() {
        loginIfNeeded();
        return new Browser.NewContextOptions().setStorageStatePath(STATE);
    }

    private static synchronized void loginIfNeeded() {
        if (loggedInAt != null && Instant.now().isBefore(loggedInAt.plus(MAX_SESSION_AGE))) {
            return;
        }

        Credentials credentials = new Credentials(required("TEST_USER_EMAIL"), required("TEST_USER_PASSWORD"));
        Instant startedAt = Instant.now();

        try (BrowserContext loginContext = browser.newContext()) {
            Page loginTab = loginContext.newPage();
            LoginPage loginPage = new LoginPage(loginTab, BASE_URL);
            loginPage.open();
            loginPage.loginAs(credentials);

            // Wait for login to finish, otherwise the token may not be stored yet
            loginTab.waitForURL("**/account");

            loginContext.storageState(new BrowserContext.StorageStateOptions().setPath(STATE));
        }
        loggedInAt = startedAt;
    }

    private static String env(String name) {
        return Objects.requireNonNull(System.getenv(name), "Environment variable not set: " + name);
    }
}
