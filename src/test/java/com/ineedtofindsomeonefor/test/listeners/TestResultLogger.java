package com.ineedtofindsomeonefor.test.listeners;

import com.ineedtofindsomeonefor.test.BaseTest;
import org.testng.IConfigurationListener;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

public class TestResultLogger implements IInvokedMethodListener, ITestListener, IConfigurationListener {

    public static final String PASS_REASON_ATTRIBUTE = "test.passReason";

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getStatus() == ITestResult.SKIP
                || !(result.getInstance() instanceof BaseTest test)) {
            return;
        }
        try {
            test.verifySoftAssertions();
        } catch (AssertionError assertionFailure) {
            if (result.getThrowable() == null) {
                result.setThrowable(assertionFailure);
            } else {
                result.getThrowable().addSuppressed(assertionFailure);
            }
            // Keep soft-assert failures on the test, so later tests can still run.
            result.setStatus(ITestResult.FAILURE);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Object reason = result.getAttribute(PASS_REASON_ATTRIBUTE);
        log(result, "[" + testId(result) + "] PASS REASON: "
                + (reason == null ? "All test steps and assertions completed successfully." : reason));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log(result, "[" + testId(result) + "] FAIL REASON: " + failureReason(result.getThrowable()));
    }

    @Override
    public void onTestFailedWithTimeout(ITestResult result) {
        onTestFailure(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() == null
                ? "A setup step or test dependency prevented execution." : failureReason(result.getThrowable());
        log(result, "[" + testId(result) + "] SKIP REASON: " + reason);
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        log(result, "[CONFIGURATION] FAIL REASON: " + result.getMethod().getMethodName()
                + " - " + failureReason(result.getThrowable()));
    }

    private String testId(ITestResult result) {
        String description = result.getMethod().getDescription();
        return description == null || description.isBlank() ? result.getMethod().getMethodName() : description;
    }

    private String failureReason(Throwable failure) {
        if (failure == null) {
            return "Test execution failed without an exception message.";
        }
        String message = failure.getMessage();
        if (message == null || message.isBlank()) {
            return failure.getCause() == null ? failure.getClass().getSimpleName() : failureReason(failure.getCause());
        }
        // Keep the useful condition/assertion details; omit verbose WebDriver metadata.
        message = message.split("\\R\\s*(?:Build info:|System info:|Driver info:|Command:|Session ID:)", 2)[0]
                .strip().replaceAll("\\s*\\R\\s*", " | ");
        if (!(failure instanceof AssertionError)) {
            message = failure.getClass().getSimpleName() + ": " + message;
        }
        for (Throwable additionalFailure : failure.getSuppressed()) {
            message += " | " + failureReason(additionalFailure);
        }
        return message;
    }

    private void log(ITestResult result, String message) {
        ITestResult previous = Reporter.getCurrentTestResult();
        try {
            Reporter.setCurrentTestResult(result);
            Reporter.log(message, true);
        } finally {
            Reporter.setCurrentTestResult(previous);
        }
    }
}
