package com.automation.tests.practice;

import com.automation.framework.base.BaseTest;
import com.automation.framework.pages.practice.BasicElementsSection;
import com.automation.framework.pages.practice.PracticeHubPage;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Smoke tests against the Test Automation Practice Hub
 * (https://gauravkhurana.com/test-automation-play/), a site built for practising
 * automation. Used in CI instead of Google, which blocks automated searches with a CAPTCHA.
 *
 * @author Automation Framework
 * @version 2.0
 */
@Epic("Practice Hub Tests")
@Feature("Smoke")
public class PracticeHubSmokeTests extends BaseTest {

    private PracticeHubPage hub;

    @BeforeMethod
    public void openHub() {
        logStep("Opening Test Automation Practice Hub");
        hub = new PracticeHubPage().open();
        Assert.assertTrue(hub.isPageLoaded(), "Practice hub should be loaded");
    }

    @Test(description = "Practice hub loads with its title and heading")
    @Story("Page Load")
    @Severity(SeverityLevel.BLOCKER)
    public void testPracticeHubLoads() {
        Assert.assertEquals(hub.getTitle(), PracticeHubPage.PAGE_TITLE, "Page title");
        Assert.assertTrue(hub.getCurrentUrl().contains(hub.getPageUrlPattern()), "URL should be the practice hub");
        logVerification("Practice hub title and heading verified");
    }

    @Test(description = "All practice sections are available as tabs")
    @Story("Navigation")
    @Severity(SeverityLevel.CRITICAL)
    public void testPracticeSectionsArePresent() {
        List<String> tabs = hub.getTabNames();
        logStep("Tabs found: " + tabs);
        Assert.assertTrue(tabs.containsAll(List.of("Overview", "Basic", "Intermediate", "Advanced")),
                "Expected core practice tabs, found: " + tabs);
    }

    @Test(description = "Submit stays disabled until the form is valid")
    @Story("Form Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void testFormBecomesValidWhenCompleted() {
        BasicElementsSection basic = hub.openBasicElements();
        Assert.assertFalse(basic.isSubmitEnabled(), "Submit should be disabled for an empty form");

        basic.fillForm("Test", "User", "test.user@example.com", "Passw0rd!123");
        Assert.assertFalse(basic.isSubmitEnabled(), "Submit should stay disabled until terms are accepted");

        basic.acceptTerms();
        Assert.assertTrue(basic.isTermsAccepted(), "Terms checkbox should be checked");
        Assert.assertTrue(basic.isSubmitEnabled(), "Submit should be enabled for a valid form");
        Assert.assertTrue(basic.getFormValidMessage().contains("Form is valid"),
                "Valid-form message should be shown");
        logVerification("Form validation enables submit once all fields and terms are complete");
    }

    @Test(description = "Enabled and disabled buttons report the right state")
    @Story("Element State")
    @Severity(SeverityLevel.NORMAL)
    public void testButtonStates() {
        BasicElementsSection basic = hub.openBasicElements();
        Assert.assertTrue(basic.isEnabledButtonEnabled(), "Enabled button should be enabled");
        Assert.assertFalse(basic.isDisabledButtonEnabled(), "Disabled button should be disabled");
    }

    @Test(description = "Email link updates as the user types")
    @Story("Dynamic Content")
    @Severity(SeverityLevel.NORMAL)
    public void testDynamicEmailLinkUpdates() {
        BasicElementsSection basic = hub.openBasicElements();
        basic.typeEmail("smoke@example.com");
        Assert.assertEquals(basic.getDynamicEmailLinkHref(), "mailto:smoke@example.com", "Link target");
        Assert.assertTrue(basic.getDynamicEmailLinkText().contains("smoke@example.com"), "Link text");
    }
}
