# Migration Guide: v1.0 → v2.0

Version 2.0 is an upgrade/security/enterprise-hardening release. It is **largely
backward compatible** for test authors — the page-object and `BaseTest` APIs are
unchanged. The notable changes are below.

## Breaking / behavioural changes

| Area | v1.0 | v2.0 | Action needed |
|------|------|------|---------------|
| **Java** | 11 | **17** (`--release 17`) | Build with JDK 17+. |
| **Driver management** | `webdrivermanager` (bonigarcia) | Built-in **Selenium Manager** | None. Remove any custom `WebDriverManager.<x>().setup()` calls you added. |
| **Logging binding** | `slf4j-log4j12` (Log4j 1.x) | `log4j-slf4j2-impl` (Log4j2) | None — behaviour is the same, logging is now via Log4j2. |
| **`--no-sandbox`** | always on | controlled by `browser.no.sandbox` (default **false**) | In CI containers add `-Dbrowser.no.sandbox=true`. |
| **Artifact version** | `1.0.0` | `2.0.0` | Update references if you depend on the jar. |

## Dependency upgrades

| Library | v1.0 | v2.0 |
|---------|------|------|
| Selenium | 4.26.0 | 4.55.0 |
| TestNG | 7.8.0 | 7.12.0 |
| ExtentReports | 5.1.1 | 5.1.2 |
| Allure (allure-java) | 2.24.0 | 3.2.0 |
| Log4j2 | 2.21.1 | 2.26.1 |
| SLF4J | 2.0.9 (+ log4j12) | 2.0.20 (log4j-slf4j2-impl) |
| Jackson | 2.16.0 | 2.23.1 |
| commons-io | 2.15.0 | 2.22.0 |
| AssertJ | 3.24.2 | 3.27.7 |
| aspectjweaver | 1.9.20.1 | 1.9.27 |
| maven-surefire | 3.2.2 | 3.5.6 (pinned, see below) |
| maven-compiler | 3.11.0 | 3.16.0 |
| allure-maven | 2.12.0 | 3.2.0 (report CLI 2.46.2) |
| maven-enforcer | — | 3.7.0 |
| Maven (wrapper) | — | 3.10.3 |

Selenium and Jackson are now managed via their **BOMs** for consistent transitive
versions.

### Things to know

- **Surefire is pinned to 3.5.x.** Surefire 3.6+ runs TestNG on the JUnit Platform and
  no longer reads TestNG suite XML files, which this framework relies on for suites,
  listeners and parallel runs. Dependabot is told to skip Surefire 3.6+.
- **Allure 3 API:** `Allure.addAttachment(...)` became `Allure.attachment(...)`. If your own
  code calls the old method, rename it (see `AllureListener`).
- **Grid runs now send full browser options** (headless, sandbox, prefs) instead of just a
  browser name.
- **`BasePage.findElements` waits for presence, not visibility**, so counting or collecting
  elements no longer times out when some matches are hidden.
- **Smoke suite now targets the [Test Automation Practice Hub](https://gauravkhurana.com/test-automation-play/)**
  (`PracticeHubSmokeTests`, URL in `practice.hub.url`). Google answers automated searches with a
  reCAPTCHA, so the Google tests stay in the regression/all suites as examples but are not run in CI.
- **Maven Wrapper:** use `./mvnw` (or `mvnw.cmd` on Windows); no local Maven install needed.
- **Enforcer** fails the build on JDK < 17, Maven < 3.8, or if Log4j 1.x,
  `slf4j-log4j12` or `webdrivermanager` sneak back in.

## New capabilities

- **Automatic retries** — `RetryAnalyzer` + `RetryListener` apply `test.retry.count`
  to every test (registered in all suite XMLs).
- **Credential masking** — `ConfigurationManager.maskCredentialsInUrl()`; cloud
  grid URLs are masked in logs.
- **Browser-less unit tests** — `com.automation.tests.unit.*`, run via
  `-Dsuite=unit-tests` (`unit-tests.xml`).
- **Security profile** — optional local scan: `mvn verify -Psecurity` runs OWASP Dependency-Check (not part of CI).
- **`versions-maven-plugin`** — `mvn versions:display-dependency-updates`.
- **CI/CD** — `.github/workflows/ci.yml` and `.github/dependabot.yml`.
- **LICENSE** — MIT license file added (previously only referenced).

## Upgrade checklist

1. Install JDK 17 and point `JAVA_HOME` at it.
2. `mvn clean test -Dsuite=unit-tests` to verify the toolchain.
3. In CI, add `-Dbrowser.no.sandbox=true` to headless browser runs.
4. Remove any leftover `io.github.bonigarcia` imports in custom code.
5. (Optional) Run a local vulnerability scan with `mvn verify -Psecurity -DnvdApiKey=<key>`.
