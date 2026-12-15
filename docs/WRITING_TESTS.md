# Writing Tests

## 1. Create a Page Object

Extend `BasePage`, declare elements with `@FindBy`, and implement the two
abstract methods.

```java
public class LoginPage extends BasePage {

    @FindBy(id = "username") private WebElement username;
    @FindBy(id = "password") private WebElement password;
    @FindBy(css = "button[type='submit']") private WebElement submit;

    public LoginPage enterCredentials(String user, String pass) {
        type(By.id("username"), user);
        type(By.id("password"), pass);
        return this;
    }

    public void submit() {
        click(By.cssSelector("button[type='submit']"));
    }

    @Override public boolean isPageLoaded() {
        return isDisplayed(By.id("username"));
    }

    @Override public String getPageUrlPattern() {
        return ".*/login.*";
    }
}
```

`BasePage` already provides `click`, `type`, `getText`, `isDisplayed`, dropdown
helpers, hover/drag/scroll, JS execution and window switching.

## 2. Create a Test

Extend `BaseTest` (this wires up the driver, reporting and screenshots).

```java
@Epic("Authentication")
@Feature("Login")
public class LoginTests extends BaseTest {

    @Test(description = "Valid login lands on the dashboard")
    @Story("Happy path")
    @Severity(SeverityLevel.CRITICAL)
    public void validLogin() {
        logStep("Open login page");
        LoginPage login = new LoginPage();
        login.navigateTo(config.getApplicationUrl() + "/login");

        logStep("Submit valid credentials");
        login.enterCredentials("user", "pass").submit();

        logVerification("Dashboard is shown");
        Assert.assertTrue(new DashboardPage().isPageLoaded());
    }
}
```

`BaseTest` creates a fresh browser per `@Test` method and quits it afterward.

## 3. Use external test data

Test data lives in `src/test/resources/testdata/*.json`.

```java
TestDataUtils data = new TestDataUtils();           // also available as this.testDataUtils in BaseTest
String url   = data.getStringValue("google-test-data.json", "urls.google");
Integer min  = data.getIntegerValue("google-test-data.json", "pageValidation.minimumImageCount");
Map<String,Object> all = data.loadJsonDataAsMap("google-test-data.json");
```

Build data on the fly:

```java
Map<String,Object> payload = data.createDataBuilder()
        .addString("env", "staging")
        .addInteger("retries", 3)
        .build();
```

## 4. Waits

Never use `Thread.sleep`. Use `WaitUtils` (exposed as `waitUtils` in page objects):

```java
waitUtils.waitForElementToBeClickable(By.id("save"));
waitUtils.waitForTextToBePresent(By.id("status"), "Done");
waitUtils.waitForUrlToContain("/dashboard");
Wait<WebDriver> fluent = waitUtils.createFluentWait(20, 1);
```

## 5. Automatic retries

Failing tests are retried automatically up to `test.retry.count`
(see [`RetryAnalyzer`](../src/main/java/com/automation/framework/listeners/RetryAnalyzer.java)).
The `RetryListener` is registered in every suite XML, so no per-test annotation is
needed. To change the count:

```bash
mvn test -Dsmoke -Dtest.retry.count=2
```

## 6. Register tests in a suite

Add the class to a suite in `src/test/resources/testng-suites/`:

```xml
<class name="com.automation.tests.auth.LoginTests"/>
```

Then run it via the matching profile/suite — see [Reporting](REPORTING.md) and the
root [README](../README.md) for run commands.

## Unit (browser-less) tests

Pure-logic tests live in `com.automation.tests.unit` and run without a browser via
`-Dsuite=unit-tests`. They use **AssertJ** for fluent assertions. Add new ones here
to cover utilities and configuration logic so CI stays fast.
