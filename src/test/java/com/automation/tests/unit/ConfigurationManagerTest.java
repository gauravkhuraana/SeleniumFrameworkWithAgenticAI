package com.automation.tests.unit;

import com.automation.framework.config.ConfigurationManager;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Browser-less unit tests for {@link ConfigurationManager}.
 * These run in CI without a WebDriver and validate configuration parsing,
 * property override precedence and credential masking.
 *
 * @author Automation Framework
 * @version 2.0
 */
@Epic("Framework Unit Tests")
@Feature("Configuration Management")
public class ConfigurationManagerTest {

    private final ConfigurationManager config = ConfigurationManager.getInstance();

    @Test(description = "Singleton always returns the same instance")
    public void testSingletonInstance() {
        assertThat(ConfigurationManager.getInstance())
                .isSameAs(ConfigurationManager.getInstance());
    }

    @Test(description = "Default browser is chrome")
    public void testDefaultBrowser() {
        assertThat(config.getBrowser()).isEqualTo("chrome");
    }

    @Test(description = "Missing boolean property falls back to default")
    public void testBooleanDefault() {
        assertThat(config.getBooleanProperty("non.existent.flag", true)).isTrue();
        assertThat(config.getBooleanProperty("non.existent.flag", false)).isFalse();
    }

    @Test(description = "Missing integer property falls back to default")
    public void testIntDefault() {
        assertThat(config.getIntProperty("non.existent.number", 42)).isEqualTo(42);
    }

    @Test(description = "--no-sandbox is disabled by default for security")
    public void testNoSandboxDefaultsFalse() {
        assertThat(config.isNoSandbox()).isFalse();
    }

    @Test(description = "System property overrides file property")
    public void testSystemPropertyOverride() {
        String key = "browser.implicit.wait";
        String original = System.getProperty(key);
        try {
            System.setProperty(key, "99");
            assertThat(config.getIntProperty(key, 10)).isEqualTo(99);
        } finally {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }

    @Test(description = "Credentials embedded in a URL are masked for safe logging")
    public void testCredentialMasking() {
        String url = "https://myuser:secretKey123@hub.lambdatest.com/wd/hub";
        String masked = ConfigurationManager.maskCredentialsInUrl(url);

        assertThat(masked).isEqualTo("https://****:****@hub.lambdatest.com/wd/hub");
        assertThat(masked).doesNotContain("myuser").doesNotContain("secretKey123");
    }

    @Test(description = "Masking is null-safe and leaves credential-free URLs untouched")
    public void testCredentialMaskingEdgeCases() {
        assertThat(ConfigurationManager.maskCredentialsInUrl(null)).isNull();
        assertThat(ConfigurationManager.maskCredentialsInUrl("https://hub.lambdatest.com/wd/hub"))
                .isEqualTo("https://hub.lambdatest.com/wd/hub");
    }

    @Test(description = "Retry count is a non-negative integer")
    public void testRetryCountNonNegative() {
        assertThat(config.getRetryCount()).isGreaterThanOrEqualTo(0);
    }
}
