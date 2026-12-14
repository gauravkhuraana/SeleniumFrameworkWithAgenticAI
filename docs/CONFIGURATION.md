# Configuration

All settings live in [`src/main/resources/config/application.properties`](../src/main/resources/config/application.properties).

## Override precedence

`ConfigurationManager.getProperty()` resolves a key in this order:

1. **JVM system property** — `-Dkey=value` on the Maven/Java command line (highest)
2. **`application.properties`** value
3. **Default** passed in code (e.g. `getProperty("browser", "chrome")`)

This means any property can be overridden at runtime:

```bash
mvn test -Dsmoke -Dbrowser=firefox -Dbrowser.headless=true
```

`${...}` placeholders are resolved against other properties and then environment
variables (used for secrets such as LambdaTest credentials).

## Properties reference

### Application
| Key | Default | Description |
|-----|---------|-------------|
| `app.name` | Modern Selenium TestNG Framework | Reported in logs/reports. |
| `app.url` | https://www.google.com | Application under test. |

### Browser
| Key | Default | Description |
|-----|---------|-------------|
| `browser` | chrome | `chrome` \| `firefox` \| `edge`. |
| `browser.headless` | false | Run without a visible UI. |
| `browser.maximize` | true | Maximize window when not headless. |
| `browser.implicit.wait` | 10 | Implicit wait (seconds). |
| `browser.explicit.wait` | 30 | Default explicit wait (seconds). |
| `browser.page.load.timeout` | 30 | Page load timeout (seconds). |
| `browser.no.sandbox` | **false** | Adds `--no-sandbox` to Chrome/Edge. **Security-sensitive** — enable only in isolated CI containers. See [Security](SECURITY.md). |

### Grid
| Key | Default | Description |
|-----|---------|-------------|
| `grid.enabled` | false | Use a Selenium Grid hub. |
| `grid.hub.url` | http://localhost:4444/wd/hub | Hub URL. |

### LambdaTest (cloud)
| Key | Default | Description |
|-----|---------|-------------|
| `lambdatest.enabled` | false | Route execution to LambdaTest. |
| `lambdatest.username` | `${LAMBDATEST_USERNAME}` | From **environment variable**. |
| `lambdatest.access.key` | `${LAMBDATEST_ACCESS_KEY}` | From **environment variable**. |
| `lambdatest.grid.url` | …hub.lambdatest.com/wd/hub | Built from the above; **masked in logs**. |

### Test execution
| Key | Default | Description |
|-----|---------|-------------|
| `test.thread.count` | 1 | Parallel thread count. |
| `test.retry.count` | 1 | Retries for a failing test (see `RetryAnalyzer`). |
| `test.screenshot.on.failure` | true | Capture screenshot on failure. |
| `test.screenshot.on.pass` | false | Capture screenshot on pass. |

### Reporting
| Key | Default | Description |
|-----|---------|-------------|
| `extent.report.path` | test-output/extent-reports/extent-report.html | Extent output (timestamp appended). |
| `extent.report.title` | Automation Test Report | Document title. |
| `extent.report.name` | Test Execution Report | Report name. |
| `allure.results.directory` | target/allure-results | Allure raw results. |

### Test data & logging
| Key | Default | Description |
|-----|---------|-------------|
| `test.data.path` | src/test/resources/testdata/ | Root for JSON test data. |
| `test.data.format` | json | Test data format. |
| `log.level` | INFO | Application log level. |
| `log.file.path` | logs/automation.log | Log file. |

## Environment-specific configuration

Prefer **system properties** and **environment variables** over editing the file,
so the same artifact runs everywhere:

```bash
# CI container example (headless + sandbox disabled in an isolated runner)
mvn test -Dsmoke -Dbrowser.headless=true -Dbrowser.no.sandbox=true

# Cloud run (credentials from the environment)
export LAMBDATEST_USERNAME=...; export LAMBDATEST_ACCESS_KEY=...
mvn test -Dall -Dlambdatest.enabled=true
```
