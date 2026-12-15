# Setup & Installation

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | **17+** (LTS) | The framework compiles with `--release 17`. |
| Maven | 3.8+ | 3.9.x recommended. |
| Browser | Chrome / Firefox / Edge | A matching browser must be installed locally. |
| Git | any | For cloning / version control. |

> **Drivers:** You do **not** need to download ChromeDriver/GeckoDriver/EdgeDriver
> manually. Selenium Manager (built into Selenium 4.6+) downloads and caches the
> correct driver automatically at runtime.

## Verify your toolchain

```bash
java -version     # must report 17 or higher
mvn -version      # confirm Maven uses a JDK 17 runtime
```

If `java -version` shows an older JDK but Maven reports 17, Maven is using a
different `JAVA_HOME`. Point `JAVA_HOME` at a JDK 17 install to be safe.

## Clone & build

```bash
git clone https://github.com/gauravkhuraana/SeleniumFrameworkWithAgenticAI.git
cd SeleniumFrameworkWithAgenticAI

# Compile everything (no tests). The Maven Wrapper downloads the right Maven for you.
./mvnw clean compile test-compile      # Windows: mvnw.cmd clean compile test-compile
```

## First run

```bash
# Fast, browser-less unit tests — great for verifying the setup
mvn test -Dsuite=unit-tests

# Smoke tests against the Test Automation Practice Hub (opens a real browser)
mvn test -Dsmoke

# Headless smoke run
mvn test -Dsmoke -Dbrowser.headless=true
```

## Project layout

```
selenium-testng-framework/
├── .github/
│   ├── workflows/ci.yml      # CI pipeline
│   └── dependabot.yml        # automated dependency updates
├── docs/                     # this documentation
├── src/
│   ├── main/java/com/automation/framework/
│   │   ├── base/             # BaseTest
│   │   ├── config/           # ConfigurationManager
│   │   ├── driver/           # WebDriverFactory / WebDriverManager
│   │   ├── listeners/        # Extent, Allure, Retry
│   │   ├── pages/            # Page Object Model
│   │   ├── runner/           # Programmatic TestNG runner
│   │   └── utils/            # Wait / Screenshot / TestData helpers
│   ├── main/resources/       # application.properties, log4j2.xml
│   └── test/
│       ├── java/com/automation/tests/
│       │   ├── google/       # UI tests
│       │   └── unit/         # browser-less unit tests
│       └── resources/
│           ├── testdata/     # JSON test data
│           └── testng-suites/# suite definitions
├── pom.xml
├── LICENSE
└── README.md
```

See [Configuration](CONFIGURATION.md) next.
