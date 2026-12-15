package com.automation.framework.pages.practice;

import com.automation.framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page object for the Test Automation Practice Hub
 * (https://gauravkhurana.com/test-automation-play/).
 * The hub is a single page with tabs (Overview, Basic, Intermediate, ...); open a tab with
 * {@link #openTab(String)} or {@link #openBasicElements()}.
 *
 * @author Automation Framework
 * @version 2.0
 */
public class PracticeHubPage extends BasePage {

    public static final String PAGE_TITLE = "Test Automation Practice Hub";

    private final By heading = By.tagName("h1");
    private final By tabs = By.cssSelector("[role='tab']");

    public PracticeHubPage() {
        super();
        logger.info("PracticeHubPage initialized");
    }

    /**
     * Open the practice hub using {@code practice.hub.url}.
     * @return this page
     */
    public PracticeHubPage open() {
        navigateTo(config.getPracticeHubUrl());
        return this;
    }

    @Override
    public boolean isPageLoaded() {
        try {
            waitUtils.waitForElementToBeVisible(heading, 15);
            return getHeadingText().contains(PAGE_TITLE) && !getTabNames().isEmpty();
        } catch (Exception e) {
            logger.error("Practice hub did not load: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String getPageUrlPattern() {
        return "test-automation-play";
    }

    public String getHeadingText() {
        return getText(heading);
    }

    /**
     * @return visible tab labels in order, e.g. [Overview, Basic, Intermediate, ...]
     */
    public List<String> getTabNames() {
        return findElements(tabs).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    /**
     * Open a tab by its id suffix (overview, basic, intermediate, advanced, business,
     * system, complex, buggy).
     * @param tabKey tab id suffix
     */
    public void openTab(String tabKey) {
        By tab = By.cssSelector("button[role='tab'][id$='-trigger-" + tabKey + "']");
        logger.info("Opening practice hub tab: {}", tabKey);
        click(tab);
        waitUtils.waitForElementToBeVisible(
                By.cssSelector("[role='tabpanel'][id$='-content-" + tabKey + "'][data-state='active']"), 10);
    }

    /**
     * Open the Basic tab (form fields, checkboxes, buttons, links).
     * @return Basic elements section
     */
    public BasicElementsSection openBasicElements() {
        openTab("basic");
        return new BasicElementsSection();
    }
}
