# 📚 Documentation Index

Detailed documentation for the **Modern Selenium TestNG Framework**. These guides
are referenced from the [root README](../README.md).

| Guide | What it covers |
|-------|----------------|
| [Setup & Installation](SETUP.md) | Prerequisites, JDK/Maven setup, first run |
| [Architecture](ARCHITECTURE.md) | Layers, components, threading model, design patterns |
| [Configuration](CONFIGURATION.md) | Every property, override precedence, environments |
| [Writing Tests](WRITING_TESTS.md) | Page objects, tests, data, waits, retries |
| [Reporting](REPORTING.md) | ExtentReports, Allure, screenshots, logs |
| [CI/CD](CICD.md) | GitHub Actions, Jenkins, Dependabot |
| [Security](SECURITY.md) | Hardening, credential handling, dependency scanning |
| [Troubleshooting](TROUBLESHOOTING.md) | Common failures and fixes |
| [Migration (v1 → v2)](MIGRATION.md) | What changed in the 2.0 upgrade |

## Quick links

- Run unit tests (no browser): `mvn test -Dsuite=unit-tests`
- Run smoke tests: `mvn test -Dsmoke`
- Optional local security scan: `mvn verify -Psecurity`
- Check for newer dependencies: `mvn versions:display-dependency-updates`
