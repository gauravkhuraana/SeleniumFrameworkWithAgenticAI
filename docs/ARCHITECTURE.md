# Architecture

The framework is layered so that **test code never talks to Selenium directly** —
it goes through page objects, which use shared utilities, which use a thread-safe
driver, configured by a central configuration manager.

```
┌─────────────────────────────────────────────────────────┐
│ Tests (src/test)                                         │
│   GoogleHomePageTests, GoogleSearchTests, unit tests     │
└───────────────┬─────────────────────────────────────────┘
                │ extends
┌───────────────▼─────────────────────────────────────────┐
│ BaseTest  — lifecycle, screenshots, logging, reporting   │
└───────────────┬─────────────────────────────────────────┘
                │ uses
┌───────────────▼─────────────────────────────────────────┐
│ Page Objects (BasePage + GoogleHomePage, …)              │
└───────────────┬─────────────────────────────────────────┘
                │ uses
┌───────────────▼───────────────┬─────────────────────────┐
│ Utils (Wait/Screenshot/Data)  │ Listeners (Extent/Allure │
│                               │ /Retry)                  │
└───────────────┬───────────────┴─────────────────────────┘
                │ uses
┌───────────────▼─────────────────────────────────────────┐
│ WebDriverManager (ThreadLocal)  →  WebDriverFactory      │
└───────────────┬─────────────────────────────────────────┘
                │ reads
┌───────────────▼─────────────────────────────────────────┐
│ ConfigurationManager (singleton)  ← application.properties│
└──────────────────────────────────────────────────────────┘
```

## Key components

| Component | Responsibility |
|-----------|----------------|
| `ConfigurationManager` | Singleton; loads `application.properties`, resolves `${...}` placeholders, applies **system-property overrides**, masks credentials. |
| `WebDriverFactory` | Builds Chrome/Firefox/Edge/Grid/LambdaTest drivers. Drivers resolved by **Selenium Manager** (no third-party driver manager). |
| `WebDriverManager` | `ThreadLocal<WebDriver>` lifecycle — safe for parallel execution. (Framework class; not the bonigarcia library.) |
| `BasePage` | Common UI actions (click, type, waits, JS, windows, dropdowns). |
| `WaitUtils` | Explicit / fluent waits wrapping `ExpectedConditions`. |
| `BaseTest` | TestNG `@Before/@After` hooks, environment logging, screenshot-on-failure. |
| `ExtentReportListener` | HTML reports via ExtentSpark. |
| `AllureListener` | Allure steps, attachments (screenshot, page source, failure info). |
| `RetryAnalyzer` / `RetryListener` | Auto-retries failed tests up to `test.retry.count`. |

## Design patterns

- **Page Object Model** — UI structure encapsulated in page classes.
- **Singleton** — `ConfigurationManager`.
- **Factory** — `WebDriverFactory`.
- **ThreadLocal / Object pool** — per-thread driver isolation for parallelism.
- **Builder** — `TestDataUtils.TestDataBuilder`.

## Threading model

Each test method gets its own `WebDriver` stored in a `ThreadLocal`, created in
`@BeforeMethod` and quit in `@AfterMethod`. This lets TestNG run methods/classes in
parallel (`parallel="methods"`, `thread-count=N`) without drivers colliding.

## Driver resolution (Selenium Manager)

Since Selenium 4.6 the bundled **Selenium Manager** automatically discovers the
installed browser, downloads the matching driver, and caches it. The framework
therefore declares **no** `webdrivermanager` dependency — reducing the dependency
surface and one supply-chain risk. See [Migration](MIGRATION.md).
