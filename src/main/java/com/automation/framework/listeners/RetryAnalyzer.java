package com.automation.framework.listeners;

import com.automation.framework.config.ConfigurationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer that re-runs failed tests up to the configured
 * {@code test.retry.count} number of times. This improves stability against
 * flaky UI tests without masking genuine failures.
 *
 * @author Automation Framework
 * @version 2.0
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger logger = LoggerFactory.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRY_COUNT = ConfigurationManager.getInstance().getRetryCount();

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            logger.warn("Retrying test '{}' (attempt {} of {}) after failure: {}",
                    result.getName(), retryCount, MAX_RETRY_COUNT,
                    result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown");
            return true;
        }
        return false;
    }

    /**
     * @return the maximum number of retries applied to a failing test
     */
    public static int getMaxRetryCount() {
        return MAX_RETRY_COUNT;
    }
}
