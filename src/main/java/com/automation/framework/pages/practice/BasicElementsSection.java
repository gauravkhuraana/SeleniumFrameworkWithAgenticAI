package com.automation.framework.pages.practice;

import com.automation.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * Page component for the "Basic" tab of the Test Automation Practice Hub:
 * a registration-style form, checkboxes, buttons and dynamic links.
 * All locators use the site's stable {@code data-testid} attributes.
 *
 * @author Automation Framework
 * @version 2.0
 */
public class BasicElementsSection extends BasePage {

    private static By testId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    private final By firstName = testId("first-name-input");
    private final By lastName = testId("last-name-input");
    private final By email = testId("email-input");
    private final By password = testId("password-input");
    private final By confirmPassword = testId("confirm-password-input");
    private final By termsCheckbox = testId("terms-checkbox");
    private final By submitButton = testId("submit-form");
    private final By formValidMessage = testId("form-valid-message");
    private final By disabledButton = testId("disabled-button");
    private final By enabledButton = testId("enabled-button");
    private final By dynamicEmailLink = testId("dynamic-email-link");

    public BasicElementsSection() {
        super();
    }

    @Override
    public boolean isPageLoaded() {
        return isDisplayed(firstName);
    }

    @Override
    public String getPageUrlPattern() {
        return "test-automation-play";
    }

    /**
     * Fill the required text fields of the form.
     * @return this section
     */
    public BasicElementsSection fillForm(String first, String last, String emailAddress, String pwd) {
        type(firstName, first);
        type(lastName, last);
        type(email, emailAddress);
        type(password, pwd);
        type(confirmPassword, pwd);
        return this;
    }

    public BasicElementsSection typeEmail(String emailAddress) {
        type(email, emailAddress);
        return this;
    }

    public BasicElementsSection acceptTerms() {
        if (!isTermsAccepted()) {
            clickInView(termsCheckbox);
        }
        return this;
    }

    /** Radix checkboxes are buttons; their state lives in {@code data-state}. */
    public boolean isTermsAccepted() {
        return "checked".equals(getAttribute(termsCheckbox, "data-state"));
    }

    public boolean isSubmitEnabled() {
        return findElement(submitButton).isEnabled();
    }

    public boolean isFormValidMessageShown() {
        return !driver.findElements(formValidMessage).isEmpty() && isDisplayed(formValidMessage);
    }

    public String getFormValidMessage() {
        return getText(formValidMessage);
    }

    public boolean isDisabledButtonEnabled() {
        return findElement(disabledButton).isEnabled();
    }

    public boolean isEnabledButtonEnabled() {
        return findElement(enabledButton).isEnabled();
    }

    public String getDynamicEmailLinkText() {
        return getText(dynamicEmailLink);
    }

    public String getDynamicEmailLinkHref() {
        return getAttribute(dynamicEmailLink, "href");
    }

    /** Scroll to the element first: sticky layout parts can otherwise intercept the click. */
    private void clickInView(By locator) {
        WebElement element = findElement(locator);
        jsExecutor.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        click(locator);
    }
}
