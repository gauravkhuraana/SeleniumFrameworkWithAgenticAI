package com.automation.framework.driver;

import com.automation.framework.config.ConfigurationManager;
import org.openqa.selenium.BuildInfo;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * WebDriver Factory for creating and managing WebDriver instances
 * Supports local, grid, and cloud (LambdaTest) execution.
 * Browser drivers are resolved automatically by Selenium Manager (built into
 * Selenium 4.6+), so no third-party driver manager is required.
 * 
 * @author Automation Framework
 * @version 2.0
 */
public class WebDriverFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(WebDriverFactory.class);
    private static final ConfigurationManager config = ConfigurationManager.getInstance();
    
    /**
     * Create WebDriver instance based on configuration
     * @param browser Browser name
     * @return WebDriver instance
     */
    public static WebDriver createDriver(String browser) {
        WebDriver driver;
        
        if (config.isLambdaTestEnabled()) {
            driver = createLambdaTestDriver(browser);
        } else if (config.isGridEnabled()) {
            driver = createGridDriver(browser);
        } else {
            driver = createLocalDriver(browser);
        }
        
        configureDriver(driver);
        return driver;
    }
    
    /**
     * Create WebDriver instance using default browser from config
     * @return WebDriver instance
     */
    public static WebDriver createDriver() {
        return createDriver(config.getBrowser());
    }
    
    /**
     * Create local WebDriver instance
     * @param browser Browser name
     * @return WebDriver instance
     */
    private static WebDriver createLocalDriver(String browser) {
        logger.info("Creating local WebDriver for browser: {}", browser);
        
        switch (browser.toLowerCase()) {
            case "chrome":
                return createChromeDriver();
            case "firefox":
                return createFirefoxDriver();
            case "edge":
                return createEdgeDriver();
            default:
                logger.warn("Unsupported browser: {}. Defaulting to Chrome", browser);
                return createChromeDriver();
        }
    }
    
    /**
     * Create Chrome WebDriver
     * @return ChromeDriver instance
     */
    private static WebDriver createChromeDriver() {
        // Driver binary resolved automatically by Selenium Manager.
        ChromeOptions options = buildChromeOptions();
        logger.info("Creating ChromeDriver with options: {}", options.asMap());
        return new ChromeDriver(options);
    }

    /**
     * Build Chrome options from configuration (used for local and grid runs).
     * @return configured ChromeOptions
     */
    public static ChromeOptions buildChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        
        // Basic Chrome options
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-popup-blocking");
        
        // Security: only disable the sandbox when explicitly configured
        // (e.g. inside a trusted, isolated CI container).
        if (config.isNoSandbox()) {
            options.addArguments("--no-sandbox");
            logger.warn("Chrome sandbox disabled (--no-sandbox). Use only in isolated CI environments.");
        }
        
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            logger.info("Running Chrome in headless mode");
        }
        
        if (config.shouldMaximize()) {
            options.addArguments("--start-maximized");
        }
        
        // Performance optimizations
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        prefs.put("profile.default_content_settings.popups", 0);
        options.setExperimentalOption("prefs", prefs);
        return options;
    }
    
    /**
     * Create Firefox WebDriver
     * @return FirefoxDriver instance
     */
    private static WebDriver createFirefoxDriver() {
        // Driver binary resolved automatically by Selenium Manager.
        logger.info("Creating FirefoxDriver with options");
        return new FirefoxDriver(buildFirefoxOptions());
    }

    /**
     * Build Firefox options from configuration (used for local and grid runs).
     * @return configured FirefoxOptions
     */
    public static FirefoxOptions buildFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        
        if (config.isHeadless()) {
            options.addArguments("--headless");
            logger.info("Running Firefox in headless mode");
        }
        
        // Firefox preferences
        options.addPreference("dom.webnotifications.enabled", false);
        options.addPreference("dom.push.enabled", false);
        options.addPreference("browser.download.folderList", 2);
        return options;
    }
    
    /**
     * Create Edge WebDriver
     * @return EdgeDriver instance
     */
    private static WebDriver createEdgeDriver() {
        // Driver binary resolved automatically by Selenium Manager.
        logger.info("Creating EdgeDriver with options");
        return new EdgeDriver(buildEdgeOptions());
    }

    /**
     * Build Edge options from configuration (used for local and grid runs).
     * @return configured EdgeOptions
     */
    public static EdgeOptions buildEdgeOptions() {
        EdgeOptions options = new EdgeOptions();
        
        // Basic Edge options
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        
        // Security: only disable the sandbox when explicitly configured.
        if (config.isNoSandbox()) {
            options.addArguments("--no-sandbox");
            logger.warn("Edge sandbox disabled (--no-sandbox). Use only in isolated CI environments.");
        }
        
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
            logger.info("Running Edge in headless mode");
        }
        
        if (config.shouldMaximize()) {
            options.addArguments("--start-maximized");
        }
        return options;
    }

    /**
     * Build browser options for the given browser name, defaulting to Chrome.
     * @param browser Browser name
     * @return browser-specific options carrying headless/sandbox/etc. settings
     */
    public static MutableCapabilities buildOptions(String browser) {
        switch (browser == null ? "" : browser.toLowerCase()) {
            case "firefox":
                return buildFirefoxOptions();
            case "edge":
                return buildEdgeOptions();
            case "chrome":
                return buildChromeOptions();
            default:
                logger.warn("Unsupported browser: {}. Defaulting to Chrome", browser);
                return buildChromeOptions();
        }
    }

    /**
     * Parse a URL string without the constructor deprecated in Java 20+.
     * @param url URL string
     * @return URL
     * @throws MalformedURLException if the URL is invalid
     */
    public static URL toUrl(String url) throws MalformedURLException {
        try {
            return URI.create(url).toURL();
        } catch (IllegalArgumentException e) {
            MalformedURLException ex = new MalformedURLException(e.getMessage());
            ex.initCause(e);
            throw ex;
        }
    }
    
    /**
     * Create Grid WebDriver instance
     * @param browser Browser name
     * @return RemoteWebDriver instance
     */
    private static WebDriver createGridDriver(String browser) {
        logger.info("Creating Grid WebDriver for browser: {}", browser);
        
        // Send the same options as local runs so headless, sandbox and prefs apply on the grid too.
        Capabilities capabilities = buildOptions(browser);
        
        try {
            URL gridUrl = toUrl(config.getGridHubUrl());
            logger.info("Connecting to Grid Hub: {}", gridUrl);
            return new RemoteWebDriver(gridUrl, capabilities);
        } catch (MalformedURLException e) {
            logger.error("Invalid Grid Hub URL: {}", config.getGridHubUrl(), e);
            throw new RuntimeException("Invalid Grid Hub URL", e);
        }
    }
    
    /**
     * Create LambdaTest WebDriver instance
     * @param browser Browser name
     * @return RemoteWebDriver instance
     */
    private static WebDriver createLambdaTestDriver(String browser) {
        logger.info("Creating LambdaTest WebDriver for browser: {}", browser);
        
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("browserName", browser);
        capabilities.setCapability("browserVersion", "latest");
        capabilities.setCapability("platformName", "Windows 11");
        
        // LambdaTest specific capabilities
        Map<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("username", config.getLambdaTestUsername());
        ltOptions.put("accessKey", config.getLambdaTestAccessKey());
        ltOptions.put("project", config.getApplicationName());
        ltOptions.put("build", "Build-" + System.currentTimeMillis());
        ltOptions.put("name", "Test-" + System.currentTimeMillis());
        // Keep the cloud grid on the same Selenium version as the client library.
        ltOptions.put("selenium_version", new BuildInfo().getReleaseLabel());
        ltOptions.put("w3c", true);
        ltOptions.put("plugin", "java-testNG");
        ltOptions.put("video", true);
        ltOptions.put("screenshot", true);
        ltOptions.put("network", true);
        ltOptions.put("console", true);
        ltOptions.put("visual", true);
        
        capabilities.setCapability("LT:Options", ltOptions);
        
        try {
            URL lambdaTestUrl = toUrl(config.getLambdaTestGridUrl());
            logger.info("Connecting to LambdaTest Grid: {}", config.getMaskedLambdaTestGridUrl());
            return new RemoteWebDriver(lambdaTestUrl, capabilities);
        } catch (MalformedURLException e) {
            logger.error("Invalid LambdaTest Grid URL: {}", config.getMaskedLambdaTestGridUrl(), e);
            throw new RuntimeException("Invalid LambdaTest Grid URL", e);
        }
    }
    
    /**
     * Configure WebDriver with timeouts and other settings
     * @param driver WebDriver instance
     */
    private static void configureDriver(WebDriver driver) {
        logger.info("Configuring WebDriver timeouts and settings");
        
        // Set timeouts
        driver.manage().timeouts()
            .implicitlyWait(Duration.ofSeconds(config.getImplicitWait()))
            .pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        
        // Maximize window if not headless and not already maximized
        if (!config.isHeadless() && config.shouldMaximize()) {
            try {
                driver.manage().window().maximize();
                logger.info("Browser window maximized");
            } catch (Exception e) {
                logger.warn("Could not maximize browser window: {}", e.getMessage());
            }
        }
        
        logger.info("WebDriver configured successfully");
    }
    
    /**
     * Get browser-specific capabilities for remote execution
     * @param browser Browser name
     * @return DesiredCapabilities
     */
    public static DesiredCapabilities getBrowserCapabilities(String browser) {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        
        switch (browser.toLowerCase()) {
            case "chrome":
                capabilities.setBrowserName("chrome");
                ChromeOptions chromeOptions = new ChromeOptions();
                capabilities.merge(chromeOptions);
                break;
            case "firefox":
                capabilities.setBrowserName("firefox");
                capabilities.merge(new FirefoxOptions());
                break;
            case "edge":
                capabilities.setBrowserName("MicrosoftEdge");
                EdgeOptions edgeOptions = new EdgeOptions();
                capabilities.merge(edgeOptions);
                break;
            default:
                logger.warn("Unsupported browser for capabilities: {}. Using chrome", browser);
                capabilities.setBrowserName("chrome");
                ChromeOptions defaultChromeOptions = new ChromeOptions();
                capabilities.merge(defaultChromeOptions);
        }
        
        return capabilities;
    }
}
