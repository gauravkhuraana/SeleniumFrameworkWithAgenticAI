package com.automation.tests.unit;

import com.automation.framework.utils.TestDataUtils;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Browser-less unit tests for {@link TestDataUtils}.
 * Validates JSON loading, key-path navigation, typed accessors and the
 * fluent {@code TestDataBuilder} without needing a WebDriver.
 *
 * @author Automation Framework
 * @version 2.0
 */
@Epic("Framework Unit Tests")
@Feature("Test Data Management")
public class TestDataUtilsTest {

    private static final String DATA_FILE = "google-test-data.json";

    private final TestDataUtils testDataUtils = new TestDataUtils();

    @Test(description = "JSON test data loads into a Map")
    public void testLoadJsonAsMap() {
        Map<String, Object> data = testDataUtils.loadJsonDataAsMap(DATA_FILE);
        assertThat(data).isNotNull().containsKeys("searchQueries", "pageValidation", "urls", "timeouts");
    }

    @Test(description = "String values resolve via dot-separated key path")
    public void testGetStringValueByKeyPath() {
        String googleUrl = testDataUtils.getStringValue(DATA_FILE, "urls.google");
        assertThat(googleUrl).isEqualTo("https://www.google.com");
    }

    @Test(description = "Integer values resolve via dot-separated key path")
    public void testGetIntegerValueByKeyPath() {
        Integer minImages = testDataUtils.getIntegerValue(DATA_FILE, "pageValidation.minimumImageCount");
        assertThat(minImages).isEqualTo(1);
    }

    @Test(description = "Unknown key paths return null instead of throwing")
    public void testUnknownKeyPathReturnsNull() {
        assertThat(testDataUtils.getValueByKeyPath(DATA_FILE, "does.not.exist")).isNull();
    }

    @Test(description = "TestDataBuilder builds a map and serialises to JSON")
    public void testTestDataBuilder() {
        Map<String, Object> built = testDataUtils.createDataBuilder()
                .addString("username", "qa-user")
                .addInteger("attempts", 3)
                .addBoolean("active", true)
                .build();

        assertThat(built)
                .containsEntry("username", "qa-user")
                .containsEntry("attempts", 3)
                .containsEntry("active", true);

        String json = testDataUtils.createDataBuilder()
                .addString("env", "staging")
                .buildAsJson();
        assertThat(json).contains("env").contains("staging");
    }
}
