package com.automation.framework.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * TestNG annotation transformer that automatically attaches {@link RetryAnalyzer}
 * to every {@code @Test} method, so individual tests do not need to declare it.
 *
 * Register via a TestNG suite {@code <listeners>} block or the ServiceLoader
 * file {@code META-INF/services/org.testng.ITestNGListener}.
 *
 * @author Automation Framework
 * @version 2.0
 */
public class RetryListener implements IAnnotationTransformer {

    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                          Constructor testConstructor, Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null
                || annotation.getRetryAnalyzerClass() == org.testng.internal.annotations.DisabledRetryAnalyzer.class) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
