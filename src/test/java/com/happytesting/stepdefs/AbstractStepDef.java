package com.happytesting.stepdefs;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.happytesting.core.HappyTestingTestException;
import com.happytesting.core.context.ParamReplacer;
import com.happytesting.core.context.ScenarioContext;
import com.happytesting.core.data.DataUtils;
import com.happytesting.core.logger.LogHelper;
import net.datafaker.Faker;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.ConversionService;

public abstract class AbstractStepDef {

    @Autowired
    public ScenarioContext scenarioContext;

    @Autowired
    public ParamReplacer paramReplacer;

    @Autowired
    protected DataUtils dataUtils;

    @Autowired
    protected ConversionService conversionService;

    @Autowired
    protected Faker faker;

    protected Supplier<Path> currentDownloadLogPath = () -> Path.of("target/logs", LogHelper.getCurrentLogName(), "download");

    protected <T> T retryUntilNotNull(Callable<T> callable, Duration timeout) {
        return retryUntil(callable, Objects::nonNull, 5, timeout);
    }

    protected <T> List<T> retryUntilNotEmpty(Callable<List<T>> callable, int pollingSeconds, Duration timeout) {
        return retryUntil(callable, result -> result != null && !result.isEmpty(), pollingSeconds, timeout);
    }

    protected <T> T retryUntil(Callable<T> callable, Predicate<T> predicate, int pollingSeconds, Duration timeout) {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicInteger counter = new AtomicInteger(0);
        try {
            Awaitility.await()
                    .atMost(timeout)
                    .pollInterval(pollingSeconds, TimeUnit.SECONDS)
                    .until(() -> {
                        T value = callable.call();
                        result.set(value);
                        counter.incrementAndGet();
                        return predicate.test(value);
                    });
        } catch (ConditionTimeoutException ignore) {
            if (counter.get() == 0) {
                throw new HappyTestingTestException("Callable Result is not evaluated within provided timeout: %ds".formatted(timeout.getSeconds()));
            }
        }

        return result.get();
    }
}
