package org.example.tests;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

public abstract class BaseTest {
    protected static final String BASE_URL = System.getProperty("baseUrl", "https://practicesoftwaretesting.com");

    private static Playwright playwright;
    protected static Browser browser;

    private BrowserContext context;
    protected Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        // Toolshop uses data-test, not Playwright's default data-testid
        playwright.selectors().setTestIdAttribute("data-test");
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false));
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    /** Subclasses override this to change how each test's context is created. */
    protected Browser.NewContextOptions contextOptions() {
        return new Browser.NewContextOptions();
    }

    @BeforeEach
    void createContext() {
        context = browser.newContext(contextOptions());
        page = context.newPage();

        // Diagnostics: must be registered before any navigation
        page.onConsoleMessage(m -> System.out.println("CONSOLE: " + m.text()));
        page.onPageError(e -> System.out.println("PAGE ERROR: " + e));
        page.onRequestFailed(r -> System.out.println("REQ FAILED: " + r.url() + " " + r.failure()));
        page.onResponse(r -> {
            if (r.status() >= 400 || r.request().isNavigationRequest()) {
                System.out.println("HTTP " + r.status() + " " + r.url());
            }
        });
    }

    @AfterEach
    void closeContext(TestInfo testInfo) {
        if (context == null) {
            return; // setup failed before a context existed
        }
        try {
            System.out.println("END STATE: url=" + page.url() + " title=" + page.title());
            String name = testInfo.getDisplayName().replaceAll("[^a-zA-Z0-9]", "_");
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(Paths.get("target/screenshots/" + name + ".png")));
        } catch (Exception e) {
            System.out.println("Diagnostics failed: " + e.getMessage());
        }
        context.close();
    }
}
