package com.automation.tests.unit;

import com.automation.framework.driver.WebDriverFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.Test;

import java.net.MalformedURLException;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Browser-less unit tests for {@link WebDriverFactory} option building.
 * No browser is launched: only the capabilities sent to local/grid drivers are checked.
 */
@Epic("Framework Unit Tests")
@Feature("Driver Factory")
public class WebDriverFactoryTest {

    @Test(description = "Browser name maps to the matching options type")
    public void testBuildOptionsPerBrowser() {
        assertThat(WebDriverFactory.buildOptions("chrome")).isInstanceOf(ChromeOptions.class);
        assertThat(WebDriverFactory.buildOptions("FIREFOX")).isInstanceOf(FirefoxOptions.class);
        assertThat(WebDriverFactory.buildOptions("edge")).isInstanceOf(EdgeOptions.class);
    }

    @Test(description = "Unknown or missing browser falls back to Chrome")
    public void testBuildOptionsFallsBackToChrome() {
        assertThat(WebDriverFactory.buildOptions("safari-tech-preview")).isInstanceOf(ChromeOptions.class);
        assertThat(WebDriverFactory.buildOptions(null)).isInstanceOf(ChromeOptions.class);
    }

    @Test(description = "Chrome sandbox stays enabled unless browser.no.sandbox is set")
    public void testChromeSandboxEnabledByDefault() {
        assertThat(chromeArgs(WebDriverFactory.buildChromeOptions())).doesNotContain("--no-sandbox");
    }

    @Test(description = "Chrome blocks notifications through prefs")
    @SuppressWarnings("unchecked")
    public void testChromeNotificationPrefs() {
        Map<String, Object> goog = (Map<String, Object>) WebDriverFactory.buildChromeOptions()
                .asMap().get("goog:chromeOptions");
        Map<String, Object> prefs = (Map<String, Object>) goog.get("prefs");
        assertThat(prefs).containsEntry("profile.default_content_setting_values.notifications", 2);
    }

    @Test(description = "Valid URLs parse without the deprecated URL constructor")
    public void testToUrlValid() throws MalformedURLException {
        assertThat(WebDriverFactory.toUrl("http://localhost:4444/wd/hub").getPort()).isEqualTo(4444);
    }

    @Test(description = "Invalid URLs raise MalformedURLException")
    public void testToUrlInvalid() {
        assertThatThrownBy(() -> WebDriverFactory.toUrl("not a url"))
                .isInstanceOf(MalformedURLException.class);
        assertThatThrownBy(() -> WebDriverFactory.toUrl("relative/path"))
                .isInstanceOf(MalformedURLException.class);
    }

    @SuppressWarnings("unchecked")
    private static List<String> chromeArgs(MutableCapabilities options) {
        Map<String, Object> goog = (Map<String, Object>) options.asMap().get("goog:chromeOptions");
        return (List<String>) goog.get("args");
    }
}
