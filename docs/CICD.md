# CI/CD

## GitHub Actions (included)

The pipeline [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs on every
push / pull request to `main`/`master` and has two jobs:

1. **Build & Unit Tests** — compiles and runs the fast, browser-less suite
   (`-Dsuite=unit-tests`). Uploads Surefire reports.
2. **UI Smoke Tests** — runs `-Dsmoke` (the [Test Automation Practice Hub](https://gauravkhurana.com/test-automation-play/)
   tests; Google blocks automated searches with a CAPTCHA, so it is not used in CI) headless on the Ubuntu runner with
   `-Dbrowser.no.sandbox=true` (the runner is an isolated, trusted container).
   Uploads Allure + Extent + Surefire artifacts.

Vulnerable dependencies are tracked by **Dependabot** rather than a CI scan. An optional
OWASP scan can still be run locally (see [Security](SECURITY.md)).

All actions are pinned to current major versions (`checkout@v7`,
`setup-java@v6`, `upload-artifact@v7`), Maven dependencies are cached, the build uses
the Maven Wrapper (`./mvnw`), and unit tests run on both JDK 17 and JDK 21.

### Dependabot

[`.github/dependabot.yml`](../.github/dependabot.yml) opens weekly PRs for outdated
Maven dependencies/plugins and GitHub Actions — keeping the project patched against
newly disclosed CVEs with minimal effort.

## Jenkins (declarative pipeline)

```groovy
pipeline {
    agent any
    tools { jdk 'jdk-17'; maven 'maven-3.9' }
    stages {
        stage('Checkout')      { steps { checkout scm } }
        stage('Unit Tests')    { steps { sh 'mvn -B test -Dsuite=unit-tests' } }
        stage('Smoke')         { steps { sh 'mvn -B test -Dsmoke -Dbrowser.headless=true -Dbrowser.no.sandbox=true' } }
        stage('Regression')    {
            when { branch 'main' }
            steps { sh 'mvn -B test -Dregression -Dbrowser.headless=true -Dbrowser.no.sandbox=true' }
        }
        stage('Reports') {
            steps {
                sh 'mvn allure:report'
                publishHTML([reportDir: 'target/site/allure-maven-plugin',
                             reportFiles: 'index.html', reportName: 'Allure Report',
                             keepAll: true, alwaysLinkToLastBuild: true, allowMissing: false])
            }
        }
    }
    post { always { junit 'target/surefire-reports/*.xml' } }
}
```

## Tips for containerised runners

- Always run headless: `-Dbrowser.headless=true`.
- Disable the sandbox **only** inside the isolated CI container:
  `-Dbrowser.no.sandbox=true` (never on a shared workstation — see
  [Security](SECURITY.md)).
- Selenium Manager downloads drivers automatically; ensure the runner has
  outbound HTTPS access (or pre-seed the Selenium Manager cache).
