# Playwright Demo

End-to-end UI tests for the [Practice Software Testing "Toolshop"](https://practicesoftwaretesting.com) application, written with **Playwright for Java**. In CI the tests run against a **Dockerized copy of Toolshop** started on the GitHub Actions runner, and the results are published as an **Allure report on GitHub Pages**.

![Playwright-Tests](https://github.com/<owner>/playwright-demo/actions/workflows/ci.yml/badge.svg)

**Latest test report:** `https://<owner>.github.io/playwright-demo/` (published from `master`)

## Contents

- [Tech stack](#tech-stack)
- [Key classes](#key-classes)
- [Getting started](#getting-started)
- [Configuration and secrets](#configuration-and-secrets)
- [Running Toolshop locally](#running-toolshop-locally)
- [Running the tests](#running-the-tests)
- [Continuous integration](#continuous-integration)
- [Conventions](#conventions)
- [Troubleshooting](#troubleshooting)

## Tech stack

| Tool | Purpose |
| --- | --- |
| Java (Temurin 26 in CI) | Language. Records are used for test data |
| Maven | Build and dependency management |
| Playwright for Java | Browser automation and auto-waiting assertions |
| JUnit 5 | Test runner |
| dotenv-java | Loads local secrets from a `.env` file |
| Allure | Test reporting |
| Docker Compose | Runs the Toolshop application under test |
| GitHub Actions + GitHub Pages | Runs the suite and publishes the report |

## Key classes

| Class | Responsibility |
| --- | --- |
| `LoginPage` | Locators and actions for `/auth/login`. `open()` navigates, `loginAs(Credentials)` fills the form and submits. |
| `AccountPage` | Locators for the account area (`/auth/account`), including the navigation items exposed through `myAccountBars()`. |
| `Credentials` | A record holding `email` and `password`. Its `toString()` masks the password so it can't leak into logs or reports. |
| `TestUsers` | Reads credentials from environment variables (or `.env` locally) and returns `Credentials` objects. Fails fast with a clear message if a variable is missing. |

## Getting started

### Prerequisites

- A JDK matching the version used in CI (currently 26)
- Maven 3.9 or later
- Docker with Compose (to run Toolshop locally)
- Node.js 22 (only needed to generate the Allure report locally)

### Setup

1. Clone the repository.
2. Create your local secrets file from the template:

   ```bash
   cp .env.example .env
   ```

3. Open `.env` and fill in the credentials of a test account that exists in Toolshop.
4. Install Chromium and its OS dependencies (first run only):

   ```bash
   mvn exec:java -Dexec.classpathScope=test -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps chromium"
   ```

## Configuration and secrets

### Environment variables (secrets)

| Variable | Required | Description |
| --- | --- | --- |
| `TEST_USER_EMAIL` | Yes | Email of the test account used for login tests |
| `TEST_USER_PASSWORD` | Yes | Password of that account |

### System properties (passed to Maven with `-D`)

| Property | Example | Description |
| --- | --- | --- |
| `baseUrl` | `http://localhost:4200` | Site under test. CI points this at the local Toolshop container |
| `browser` | `chrome` | Browser the tests launch |
| `headless` | `true` | Run without a visible browser window (used in CI) |

### How secrets are handled

Passwords are used by the tests but never stored in the code or the repository.

- **Local development:** secrets live in a `.env` file in the project root. `.env` is listed in `.gitignore`, so it is never committed. A `.env.example` with placeholder values **is** committed, so teammates know which variables to set.
- **Resolution order:** `TestUsers` uses [dotenv-java](https://github.com/cdimascio/dotenv-java) with `ignoreIfMissing()`. Real environment variables take priority over `.env`, so the same code works locally (file) and in CI (environment).
- **CI:** values are stored as GitHub Actions secrets (*Settings → Secrets and variables → Actions*). The workflow maps them to the `TEST_USER_EMAIL` and `TEST_USER_PASSWORD` environment variables, and GitHub masks the values in logs automatically.
- **Accidental logging:** `Credentials.toString()` prints `password=****`, so logging or asserting on the object doesn't expose the password.
- **No hard-coded real credentials:** tests for failure cases (for example a wrong password) may use obviously fake values. Only the real test account comes from the environment.
- **Treat reports as public:** the Allure report is published to GitHub Pages, which is publicly readable for public repositories. Don't attach anything sensitive to the report, and remember that failure screenshots can capture the email field. Don't upload Playwright traces from login tests either, because traces record values passed to `fill()`.
- **Least privilege in CI:** the workflow defaults to `contents: read`. Only the report deployment job is granted `pages: write` and `id-token: write`.

Good practice that goes with this setup:

- Use a **dedicated test account** with minimal permissions, never a real user's login.
- If a saved login session (`storageState`) is ever used to skip the login form, treat that file like a password and add it to `.gitignore`.
- If a secret was ever committed, deleting it in a later commit is not enough because it remains in Git history. **Change the password first**, then optionally scrub history.

#### Checking that `.env` is really ignored

`.gitignore` only affects files Git is not already tracking. If `.env` appears in your IDE's commit window, it is already tracked:

```bash
git rm --cached .env          # stop tracking, keep the local file
git check-ignore -v .env      # should print the matching .gitignore rule
```

## Running Toolshop locally

CI runs Toolshop from its prebuilt Docker images. You can do exactly the same on your machine:

```bash
git clone https://github.com/testsmith-io/practice-software-testing toolshop
cd toolshop

# start the UI, API and database
docker compose -f docker-compose.prod.yml up --pull missing -d

# create and seed the database
docker compose -f docker-compose.prod.yml exec -T laravel-api php artisan migrate:fresh --seed
```

When it is ready:

- UI: <http://localhost:4200>
- API health check: <http://localhost:8091/status>

The seed command can fail while the containers are still starting. Wait a few seconds and run it again (CI retries it automatically). The test account in your `.env` must exist in the seeded data.

## Running the tests

```bash
mvn clean test -Dbrowser=chrome -Dheadless=true -DbaseUrl=http://localhost:4200
mvn clean test -Dtest=LoginTest ...   # run a single test class
```

Drop `-Dheadless=true` (or set it to `false`) to watch the browser.

To generate the Allure report from the results the same way CI does:

```bash
npx --yes allure generate target/allure-results -o allure-report
```

If opening `allure-report/index.html` directly shows a blank page, serve the folder with a static server, for example `npx --yes serve allure-report`.

## Continuous integration

The workflow is [`.github/workflows/ci.yml`](.github/workflows/ci.yml) and is named **Playwright-Tests**.

### Triggers and safeguards

| Setting | Behaviour |
| --- | --- |
| `push` to `master` | Runs the suite and publishes the report |
| `pull_request` | Runs the suite (the report is **not** published) |
| `workflow_dispatch` | Adds a manual **Run workflow** button in the Actions tab |
| `concurrency` | A newer push cancels an older run on the same branch, so only the latest commit is tested |
| `permissions: contents: read` | Least-privilege default for the workflow token |

### Jobs and steps

The pipeline has two jobs: `test` runs everything, and `deploy-report` publishes the report.

**Job `test`**

| Phase | Steps | What happens |
| --- | --- | --- |
| Set up | Checkout this repo, set up Java | Checks out the tests and installs Temurin 26 |
| Start Toolshop | Checkout Toolshop, set up QEMU, start containers, seed database, wait for readiness | See [How the Dockerized website is handled](#how-the-dockerized-website-is-handled) |
| Test | Install Playwright, run tests | Installs Chromium and runs `mvn clean test` against the container |
| Diagnostics | Toolshop diagnostics (on failure) | Prints container status, the API health response, and the last 100 log lines |
| Reporting | Upload screenshots, set up Node, generate Allure report, upload raw results, package report for Pages | See [Reports and artifacts](#reports-and-artifacts) |

Two steps, **Debug Allure** and **Find allure results**, only print directory listings and the Allure entry in the Maven dependency tree. They are diagnostics for report problems and can be removed once reporting is stable.

**Job `deploy-report`**

Runs after `test`, on `master` only, and deploys the packaged Allure report to GitHub Pages. It runs even if some tests failed (it only skips when the run is cancelled), so a failing run still has a report to investigate.

### How the Dockerized website is handled

Toolshop is a separate open-source project, so the workflow checks it out next to the tests and runs it from its prebuilt images.

1. **Checkout:** `testsmith-io/practice-software-testing` is cloned into a `toolshop/` folder inside the runner's workspace.
2. **QEMU:** `docker/setup-qemu-action` lets the runner execute images built for a different CPU architecture, in case a prebuilt Toolshop image doesn't match the runner's.
3. **Start:** `docker compose -f docker-compose.prod.yml up --pull missing -d` pulls any images that aren't present and starts the containers in the background.
4. **Seed:** `php artisan migrate:fresh --seed` runs inside the `laravel-api` container to build a clean database with the demo data (including the test account). The API may not be ready yet, so the step retries up to 12 times, 10 seconds apart. If every attempt fails, it prints the container logs and fails the job.
5. **Wait:** the workflow polls the UI (`http://localhost:4200`) and the API health endpoint (`http://localhost:8091/status`) every 5 seconds, for up to 60 attempts (about 5 minutes). Tests only start once **both** respond. If they never do, the step prints the runner architecture, each image's OS and architecture, the container list, and the last 100 log lines, then fails.
6. **Target:** the test step passes `-DbaseUrl=http://localhost:4200`, so the same tests that run against any other environment run against the container.
7. **Teardown:** there is no cleanup step. The runner is discarded when the job ends, and the containers go with it.

Because the site is rebuilt and reseeded on every run, tests always start from the same known data.

### Secrets in CI

Add these under *Settings → Secrets and variables → Actions → New repository secret*:

- `TEST_USER_EMAIL`
- `TEST_USER_PASSWORD`

The workflow reads them in a top-level `env:` block, which makes them available to the tests as environment variables. GitHub does not pass secrets to workflows triggered by pull requests from **forks**, so login tests will fail on fork PRs by design.

### Reports and artifacts

| Artifact | Contents | When |
| --- | --- | --- |
| `screenshots` | `target/screenshots/` | Always |
| `test-output` | `target/allure-results`, `target/screenshots`, `target/logs` | Unless the run is cancelled |
| Pages artifact | The generated `allure-report/` folder | `master` only, unless cancelled |

Download artifacts from the **Summary** page of a workflow run. The Allure report is generated with `npx --yes allure generate target/allure-results -o allure-report` (Node 22 is installed for this step).

### One-time GitHub Pages setup

Publishing only works after you enable it: *Settings → Pages → Build and deployment → Source: **GitHub Actions***. The deployed URL is shown on the `github-pages` environment of the `deploy-report` job.

## Conventions

- **Page objects describe the page, tests make the claims.** Page classes hold locators and actions. Assertions live in the test classes, for example `assertThat(accountPage.userMenu()).isVisible()`.
- **Use Playwright's `assertThat`**, not `isVisible()` in an `if`. It retries until the condition is met or times out, which avoids flaky tests. Make sure the static import is `com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat`.
- **Verify login by what the app does, not by navigating yourself.** After `loginAs(...)`, assert the URL and visible content instead of calling `accountPage.open()`. Opening the account page directly skips the redirect you are trying to test and can cancel the login request mid-flight.
- **Match URLs with a pattern when the host varies**, for example `assertThat(page).hasURL(Pattern.compile(".*/account.*"))`.
- **Fail fast on missing configuration.** `TestUsers` throws a descriptive error rather than letting a test fail later with a confusing message.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| IDE offers no Maven dependency for `dotenv-java` | The IDE's Maven index is probably empty. Add the dependency to `pom.xml` manually, then reload Maven. |
| `Credentials is abstract; cannot be instantiated` or `email()` not resolving | The import points at a library class with the same name. Remove the wrong import or rename the record to `UserCredentials`. |
| `record` is highlighted as an error | Set the language level and `maven.compiler.release` to a version that supports records (16 or later). |
| `Missing required environment variable` | Create `.env` from `.env.example`, or set the variables in your run configuration or CI secrets. |
| `.env` shows up in the commit window | See [Checking that `.env` is really ignored](#checking-that-env-is-really-ignored). |
| CI step "Wait for Toolshop" fails | Read the printed diagnostics: check the image architectures against the runner architecture, and the container logs for errors. |
| CI step "Seed database" fails after retries | The API container never became ready. Check the logs printed at the end of the step. |
| Login passes locally but fails in CI | Check the secrets match an account that exists in the freshly seeded Toolshop data. |
| `deploy-report` fails | Make sure GitHub Pages is enabled with the **GitHub Actions** source, and that the run was on `master`. |