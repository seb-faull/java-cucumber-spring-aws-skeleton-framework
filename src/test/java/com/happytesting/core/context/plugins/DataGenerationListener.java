package com.happytesting.core.context.plugins;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestRunStarted;
import lombok.extern.slf4j.Slf4j;
import org.testng.TestNG;

@Slf4j
public class DataGenerationListener implements ConcurrentEventListener {

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, this::handleTestDataGeneration);
    }

    private void handleTestDataGeneration(final TestRunStarted event) {
        if (Boolean.getBoolean("generate.data")) {
            try {
                new TestNG() {{
                    //setTestClasses(new Class[] {GenerateAggregateData.class});
                }}.run();
            } catch (Exception exception) {
                // Do not block the actual test execution
                log.error(exception.getMessage(), exception);
            }
        }
    }
}
