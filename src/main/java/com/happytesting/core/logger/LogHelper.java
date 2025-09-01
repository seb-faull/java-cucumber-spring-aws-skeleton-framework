package com.happytesting.core.logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import lombok.experimental.UtilityClass;
import org.slf4j.MDC;

@UtilityClass
public class LogHelper {

    private static final String TEST_NAME = "testName";
    private static final String INVALID_CHARACTERS_REGEX_LIST = "(-|:|;|/|\\\\|\\s|\")";
    private static final ThreadLocal<String> CURRENT_LOG_NAME = new ThreadLocal<>();
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyMMddHHmmss");

    public static void startTestLogging(String testName) {
        testName = String.format("%s %s", LocalDateTime.now().format(FORMAT), testName);
        var logName = testName.replaceAll(INVALID_CHARACTERS_REGEX_LIST, "_");
        MDC.put(TEST_NAME, logName);
        CURRENT_LOG_NAME.set(logName);
    }

    public static void stopTestLogging() {
        MDC.remove(TEST_NAME);
    }

    public static String getCurrentLogName() {
        return Objects.requireNonNullElse(CURRENT_LOG_NAME.get(), "testRun");
    }
}
