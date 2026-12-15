# Security

This framework is hardened for enterprise use. This page lists the controls in
place and the practices you should follow.

## What was fixed in v2.0

| Issue | Risk | Resolution |
|-------|------|-----------|
| `slf4j-log4j12` pulled in **Log4j 1.x** (end-of-life) | Known CVEs (e.g. CVE-2019-17571 deserialization RCE in `SocketServer`); unpatched | Replaced with `log4j-slf4j2-impl` so SLF4J 2.x binds to maintained **Log4j2**. |
| LambdaTest grid URL (with `user:accessKey`) written to logs | Credential leakage in log files / CI output | `ConfigurationManager.maskCredentialsInUrl()` masks credentials; `BaseTest` and `WebDriverFactory` log the **masked** URL only. |
| `--no-sandbox` always passed to Chrome/Edge | Disables the browser sandbox on every machine | Now gated behind `browser.no.sandbox` (**default false**); enable only in isolated CI containers. |
| `webdrivermanager` (third-party) used to fetch drivers | Extra supply-chain surface; network downloads | Removed — drivers resolved by the built-in **Selenium Manager**. |
| Outdated dependencies (Selenium, Jackson, TestNG, Log4j, etc.) | Accumulated CVEs | Upgraded to current stable releases. |

## Credential handling

- **Never** commit secrets. LambdaTest credentials are read from the
  `LAMBDATEST_USERNAME` / `LAMBDATEST_ACCESS_KEY` **environment variables**.
- The `.gitignore` already excludes `.env`, `*.key`, `*.pem`, `*.p12`, `*.jks`.
- Any URL with embedded credentials is masked before logging.

```java
ConfigurationManager.maskCredentialsInUrl(
    "https://user:key@hub.lambdatest.com/wd/hub");
// -> https://****:****@hub.lambdatest.com/wd/hub
```

## Browser sandbox

`--no-sandbox` removes a key Chromium security boundary. Keep
`browser.no.sandbox=false` on developer machines and shared infrastructure.
Only enable it inside a disposable, isolated CI container where the kernel
sandbox is unavailable:

```bash
mvn test -Dsmoke -Dbrowser.headless=true -Dbrowser.no.sandbox=true
```

## Dependency vulnerability scanning

Day to day, **Dependabot** (plus GitHub's Dependabot alerts, enabled under
Settings → Code security) flags vulnerable dependencies and opens fix PRs. CI does not
run a separate scan.

For an on-demand, local scan, the optional `security` Maven profile runs the **OWASP Dependency-Check** plugin and fails
the build on any dependency with a CVSS score ≥ 7 (High/Critical):

```bash
mvn verify -Psecurity                 # full scan, HTML + JSON report
mvn verify -Psecurity -DskipTests     # scan only
```

Reports are written to `target/security-reports/`. Provide an NVD API key for
faster scans: `-DnvdApiKey=<key>` (free from
<https://nvd.nist.gov/developers/request-an-api-key>).

Check for newer (potentially patched) versions at any time:

```bash
mvn versions:display-dependency-updates
mvn versions:display-plugin-updates
```

## Reporting a vulnerability

Please open a **private security advisory** on the GitHub repository (Security ▸
Advisories) rather than a public issue.
