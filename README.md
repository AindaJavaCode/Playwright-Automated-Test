# Playwright Automated Tests

[![Playwright Tests](https://github.com/AindaJavaCode/Playwright-Automated-Test/actions/workflows/ci.yml/badge.svg)](https://github.com/AindaJavaCode/Playwright-Automated-Test/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-26-orange)
![Playwright](https://img.shields.io/badge/Playwright-for%20Java-2EAD33)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162)
![Allure](https://img.shields.io/badge/Report-Allure-purple)

End-to-end UI tests for [Practice Software Testing's "Toolshop"](https://practicesoftwaretesting.com), an open-source e-commerce demo, written with **Playwright for Java**, **JUnit 5** and **Allure**.

In CI the suite starts its **own copy of Toolshop in Docker**, seeds it with known data, runs the tests against it and publishes an **Allure report to GitHub Pages**. Every run starts from the same clean state, so a failure points at the application or the tests, not at leftover data.

**[Latest test report](https://aindajavacode.github.io/Playwright-Automated-Test/)** · **[CI runs](https://github.com/AindaJavaCode/Playwright-Automated-Test/actions)**

## Highlights

- **Hermetic CI.** The application under test is brought up with Docker Compose on the runner, seeded, and health-checked (UI and API) before a single test runs.
- **Log in once, test many.** Tests that need a user reuse a saved Playwright session instead of driving the login form every time, while each test still gets its own isolated browser context.
- **Waits driven by events, not sleeps.** The suite uses Playwright's auto-waiting actions, retrying assertions and `waitForResponse`. There is no `Thread.sleep` anywhere.
- **Failures you can debug.** Every test logs console output, page errors, failed requests and HTTP errors, and saves a screenshot. CI uploads them and prints Toolshop's container logs when the environment itself misbehaves.
- **Secrets handled properly.** Credentials come from environment variables (GitHub Actions secrets in CI, a git-ignored `.env` locally), and `Credentials.toString()` masks the password so it can't leak into logs.
- **Layered, readable structure.** Page objects own the locators, test data lives in records, and shared browser behaviour lives in two small base classes.

## What is tested

| Test class | Login needed | Scenarios |
| --- | --- | --- |
| `LoginTest` | No | An invalid password and an unknown email are both rejected with an error. Valid credentials land on the account page with all four account navigation items visible. |
| `RegistrationTest` | No | Registering with valid, unique data returns `201 Created` from the `/users/register` API call, asserted at the network response. |
| `LandingPageTest` | No | Searching for "pliers" returns only products whose names match. |
| `ProductPageTest` | No | The product name on the listing card matches the product page. The key page elements are visible and the product image actually loaded (not a broken link). |
| `LoggedInProductTest` | Yes | Adding one item updates the basket. The basket counter stays correct after 101 additions. The quantity field shows a validation message above 99. The increment and decrement buttons work and stop at 1. |

## Architecture

```mermaid
flowchart TD
    tests["LoginTest, RegistrationTest,<br/>LandingPageTest, ProductPageTest"]
    loggedIn["LoggedInProductTest"]
    authBase["AuthenticatedTest<br/>logs in once, saves the session"]
    base["BaseTest<br/>browser, context, diagnostics, screenshots"]
    pages["Page objects<br/>Login, Account, Landing, Product, Registration"]

    tests -->|extends| base
    loggedIn -->|extends| authBase
    authBase -->|extends| base
    tests -->|uses| pages
    loggedIn -->|uses| pages
```

| Layer | Classes | Responsibility |
| --- | --- | --- |
| Base | `BaseTest` | Launches Chromium once per test class and a fresh browser context for every test. Registers the diagnostics listeners before any navigation. Saves a screenshot and the final URL after each test. |
| Authenticated base | `AuthenticatedTest` | Extends `BaseTest` and overrides one hook, `contextOptions()`, so each context starts already logged in. |
| Page objects | `LoginPage`, `AccountPage`, `LandingPage`, `ProductPage`, `RegistrationPage` | Locators and user actions for one page each. |
| Test data | `Credentials`, `RegistrationData`, `LandingPageData`, `TestUsers` | Records and small classes. `TestUsers` reads and validates secrets and fails fast with a clear message if one is missing. |
| Tests | `*Test` classes | Scenarios and assertions. |

## Design decisions

**Stable locators.** Locators use the application's `data-test` attributes through `getByTestId`. The test-id attribute is configured once in `BaseTest`, because Toolshop uses `data-test` rather than Playwright's default `data-testid`.

**Assertions live in the tests.** Page objects expose actions, locators and values. Where a page object does use Playwright's retrying `assertThat`, it is only as a synchronisation point, for example waiting for the basket counter to update or for the next page of products to replace the previous one.

**Session reuse with storage state.** `AuthenticatedTest` logs in once through the real `LoginPage`, waits for the redirect to the account page so the token is certainly stored, and saves the cookies and local storage to `target/auth/user.json`. Every test then creates a new context loaded from that file. Toolshop's access tokens are short-lived (5 minutes), so the session is refreshed after 4 minutes and a long run never hits an expired token. The saved file contains a live token and sits under `target/`, which is git-ignored. `LoginTest` deliberately extends `BaseTest` instead, so the login flow is still tested through the UI with a clean context.

**Test isolation.** Every test gets a new browser context, so cookies, local storage and the shopping cart never leak between tests. Registration uses a timestamped email address, so the test can be re-run against the same database.

**Diagnostics by default.** `BaseTest` prints console messages, uncaught page errors, failed requests, navigations and any HTTP response with status 400 or higher, then saves a screenshot named after the test. These are uploaded as a CI artifact.

**Secrets.** `TestUsers` uses [dotenv-java](https://github.com/cdimascio/dotenv-java), where real environment variables take priority over a local `.env` file, so the same code runs on a laptop and in CI. `.env` is git-ignored, the CI workflow reads the values from GitHub Actions secrets, and `Credentials.toString()` prints `password=****`.

## Continuous integration

The workflow is [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

```mermaid
flowchart LR
    a["Push or pull request"] --> b["Start Toolshop<br/>in Docker"]
    b --> c["Seed database"]
    c --> d["Wait for UI and API"]
    d --> e["Run Playwright tests"]
    e --> f["Generate Allure report"]
    f --> g["Deploy to GitHub Pages<br/>master only"]
```

| Step | What happens |
| --- | --- |
| Start Toolshop | Checks out [testsmith-io/practice-software-testing](https://github.com/testsmith-io/practice-software-testing) and starts its prebuilt images with `docker compose`. QEMU is set up so images built for another CPU architecture still run. |
| Seed | Runs `php artisan migrate:fresh --seed` for a clean database with the demo data. The API may still be starting, so this retries up to 12 times, 10 seconds apart. |
| Wait | Polls the UI (`:4200`) and the API health endpoint (`:8091/status`) for up to 5 minutes. If either never responds, it prints image architectures, container status and logs, then fails. |
| Test | Installs Chromium with its OS dependencies and runs `mvn clean test` with `-DbaseUrl=http://localhost:4200`. |
| Report | Uploads screenshots and raw results, generates the Allure report, and on `master` publishes it to GitHub Pages, even when some tests failed, so there is always something to investigate. |

Safeguards:

- A newer push cancels the run in progress on the same branch (`concurrency`).
- The workflow token is read-only by default. Only the deploy job receives `pages: write` and `id-token: write`.
- Pull requests run the tests but do not publish a report. Secrets are not passed to pull requests from forks, so the login-dependent tests are expected to fail there.
- The test account's credentials are stored as the repository secrets `TEST_USER_EMAIL` and `TEST_USER_PASSWORD`, and GitHub masks them in the logs.

## Getting started

### Prerequisites

- JDK 26 (the version set in `pom.xml` and used in CI)
- Maven 3.9 or later
- Docker with Compose, to run Toolshop locally
- Node.js 22, only to generate the Allure report locally

### 1. Install the browser

```bash
mvn exec:java -Dexec.classpathScope=test -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps chromium"
```

### 2. Start Toolshop locally

```bash
git clone https://github.com/testsmith-io/practice-software-testing ../toolshop
cd ../toolshop
docker compose -f docker-compose.prod.yml up --pull missing -d
docker compose -f docker-compose.prod.yml exec -T laravel-api php artisan migrate:fresh --seed
```

When it is ready, the UI is at <http://localhost:4200> and the API health check is at <http://localhost:8091/status>. If the seed command fails because the containers are still starting, wait a few seconds and run it again.

### 3. Add test credentials

Create a `.env` file in the project root containing a customer account that exists in the seeded Toolshop data:

```
TEST_USER_EMAIL=your-test-account@example.com
TEST_USER_PASSWORD=your-test-password
```

`.env` is git-ignored. In CI the same two names come from GitHub Actions secrets.

### 4. Run the tests

```bash
mvn clean test -DbaseUrl=http://localhost:4200

# a single class
mvn test -Dtest=LoginTest -DbaseUrl=http://localhost:4200
```

Screenshots are written to `target/screenshots/`.

### 5. View the Allure report

```bash
npx --yes allure generate target/allure-results -o allure-report
npx --yes serve allure-report
```

## Configuration

| Name | Kind | Default | Description |
| --- | --- | --- | --- |
| `TEST_USER_EMAIL` | Environment variable or `.env` | none (required) | Email of the test account |
| `TEST_USER_PASSWORD` | Environment variable or `.env` | none (required) | Password of the test account |
| `baseUrl` | Maven system property (`-DbaseUrl=...`) | `https://practicesoftwaretesting.com` | Site under test |

## Project structure

```
.
├── .github/workflows/ci.yml        CI: Toolshop in Docker, tests, Allure report, Pages deploy
├── pom.xml                         Playwright, JUnit 5, Allure, dotenv-java
└── src/test/java/org/example
    ├── model/                      Credentials, RegistrationData, LandingPageData, TestUsers
    ├── pages/                      LoginPage, AccountPage, LandingPage, ProductPage, RegistrationPage
    └── tests/                      BaseTest, AuthenticatedTest and the five test classes
```

## Roadmap

- Switch browser and headless mode through system properties. The suite currently runs headless Chromium.
- Run Firefox and WebKit as a CI matrix.
- Run tests in parallel, which needs a Playwright instance per thread. The suite currently runs sequentially.
- Set up test data through the API instead of the UI.
- Capture Playwright traces on failure, excluding login flows because traces record typed values.

## Author

Built by [@AindaJavaCode](https://github.com/AindaJavaCode).