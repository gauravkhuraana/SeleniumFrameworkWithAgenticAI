# Troubleshooting

## Build / environment

**`mvn` uses the wrong Java version**
Maven uses the JDK at `JAVA_HOME`, which may differ from the `java` on your `PATH`.
Set `JAVA_HOME` to a JDK 17 install. Verify with `mvn -version`.

**`release version 17 not supported`**
You are building with an older JDK. Install JDK 17+ and point `JAVA_HOME` at it.

**Dependencies won't download**
Check corporate proxy/mirror settings in `~/.m2/settings.xml` and outbound HTTPS
access to Maven Central.

## Driver / browser

**`SessionNotCreatedException: This version of ChromeDriver only supports Chrome version N`**
Selenium Manager normally matches the driver to your browser automatically. Update
your browser, or clear the Selenium Manager cache (`~/.cache/selenium`) and re-run.

**Browser doesn't start in CI / Docker**
Run headless and disable the sandbox **in the isolated container only**:
`-Dbrowser.headless=true -Dbrowser.no.sandbox=true`. Ensure required system
libraries (and a browser) are installed on the runner.

**`unknown error: DevToolsActivePort file doesn't exist`**
Typical in containers — add `-Dbrowser.no.sandbox=true` and run headless; ensure
`/dev/shm` is large enough (the framework already passes `--disable-dev-shm-usage`).

**Selenium Manager can't reach the network**
Pre-seed the driver cache on the runner, or allow outbound HTTPS so Selenium
Manager can download the driver.

## Tests

**A flaky test keeps failing intermittently**
Tests auto-retry up to `test.retry.count`. Increase temporarily with
`-Dtest.retry.count=2`, but fix the root cause (prefer explicit `WaitUtils` over
`Thread.sleep`).

**Google UI tests fail on element locators**
The sample tests target the live Google site, whose markup changes often. Treat
them as examples; update the `@FindBy` locators in `GoogleHomePage` if Google's UI
has changed.

**`Element not visible/clickable within timeout`**
Increase `browser.explicit.wait`, confirm the locator, or wait for the right
condition (`waitForElementToBeClickable` vs `...Visible`).

## Reporting

**Allure command not found**
Use the Maven goals (`mvn allure:serve` / `mvn allure:report`) — no separate CLI
needed. For a standalone CLI, install Allure separately.

**ExtentReport HTML is empty**
Ensure the run completed (`onFinish` flushes the report). Check
`test-output/extent-reports/` for the timestamped file.

## Security scan (optional, local only)

**OWASP dependency-check is very slow the first time**
It downloads the NVD database. Subsequent runs are cached. Add a free NVD API key
(`-DnvdApiKey=...`) to avoid rate limiting.

Still stuck? Check `logs/automation.log` and `logs/error.log`, then open an issue
with the relevant excerpt.
