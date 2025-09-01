package com.happytesting.core.context.plugins;

import static io.qameta.allure.util.ResultsUtils.getLinkTypePatternPropertyName;

import java.util.List;
import java.util.Objects;
import java.util.Properties;

import com.happytesting.core.logger.LogHelper;
import io.cucumber.datatable.DataTable;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.DataTableArgument;
import io.cucumber.plugin.event.DocStringArgument;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.StepArgument;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestCaseStarted;
import io.cucumber.plugin.event.TestRunFinished;
import io.cucumber.plugin.event.TestRunStarted;
import io.cucumber.plugin.event.TestStepFinished;
import io.cucumber.plugin.event.TestStepStarted;
import io.qameta.allure.Allure;
import io.qameta.allure.util.PropertiesUtils;
import lombok.extern.slf4j.Slf4j;
import org.testng.SkipException;

@Slf4j
public class CucumberExecutionListener implements ConcurrentEventListener {

    private final Properties allureProperties;

    public CucumberExecutionListener() {
        this.allureProperties = PropertiesUtils.loadAllureProperties();
    }

    @Override
    public void setEventPublisher(EventPublisher eventPublisher) {
        eventPublisher.registerHandlerFor(TestRunStarted.class, this::testRunStarted);
        eventPublisher.registerHandlerFor(TestRunFinished.class, this::testRunFinished);
        eventPublisher.registerHandlerFor(TestCaseStarted.class, this::handleCaseStartForLogFile);
        eventPublisher.registerHandlerFor(TestCaseStarted.class, this::handleCaseStarted);
        eventPublisher.registerHandlerFor(TestCaseStarted.class, this::handleAllureTmsLink);
        eventPublisher.registerHandlerFor(TestCaseFinished.class, this::handleCaseFinished);
        eventPublisher.registerHandlerFor(TestStepStarted.class, this::handleStepStarted);
        eventPublisher.registerHandlerFor(TestStepFinished.class, this::handleStepFinished);
    }

    private void testRunFinished(final TestRunFinished event) {
        log.info("[RUN FINISHED]");
    }

    private void testRunStarted(final TestRunStarted event) {
        log.info("[RUN STARTED]");
    }

    private void handleCaseStarted(TestCaseStarted t) {
        final String scenarioName = t.getTestCase().getName();
        log.info("[TEST STARTED]  {}", scenarioName);
    }

    private void handleCaseStartForLogFile(TestCaseStarted t) {
        LogHelper.stopTestLogging();
        LogHelper.startTestLogging(t.getTestCase().getName());
    }

    private void handleCaseFinished(TestCaseFinished t) {
        final String scenarioName = t.getTestCase().getName();

        switch (t.getResult().getStatus()) {
        case PASSED:
            log.info("[TEST FINISHED]  {}", scenarioName);
            break;
        case FAILED:
            log.error("[TEST FAILED]  {}", scenarioName);
            break;
        case SKIPPED :
            if (t.getResult().getError() instanceof SkipException skipException){
                log.warn("[Assumption FAILED]  {}", skipException.getMessage());
            }
        default:
            log.trace("[TEST {}]  {}", t.getResult().getStatus(), scenarioName);
        }
        LogHelper.stopTestLogging();
    }

    private void handleStepStarted(TestStepStarted t) {
        if (t.getTestStep() instanceof PickleStepTestStep testStep) {
            String msg = "[STEP STARTED]  " + testStep.getStep().getText();
            var stringBuilder = new StringBuilder(msg);
            if (Objects.nonNull(testStep.getStep().getArgument())) {
                StepArgument arg = testStep.getStep().getArgument();
                stringBuilder.append(System.lineSeparator());
                if (DataTableArgument.class.isAssignableFrom(arg.getClass())) {
                    stringBuilder.append(DataTable.create(((DataTableArgument) arg).cells()).toString().trim());
                } else if (DocStringArgument.class.isAssignableFrom(arg.getClass())) {
                    stringBuilder.append(((DocStringArgument) arg).getContent());
                }
            }
            log.info("{}", stringBuilder);
        }

    }

    private void handleStepFinished(TestStepFinished t) {
        if (t.getTestStep() instanceof PickleStepTestStep testStep) {
            log.info("[STEP {}]  {}", t.getResult().getStatus(), testStep.getStep().getText());
        }
        if (Status.FAILED.equals(t.getResult().getStatus())) {
            log.error("[STEP ERROR]  ", t.getResult().getError());
        }
    }

    private void handleAllureTmsLink(TestCaseStarted t) {
        String pattern = allureProperties.getProperty(getLinkTypePatternPropertyName("jira"));
        var projects = List.of("@UMTH", "@UHUB");
        t.getTestCase().getTags().stream()
                .filter(tag -> projects.stream().anyMatch(tag::startsWith))
                .map(tag -> tag.substring(1))
                .forEach(ticketId -> Allure.tms(ticketId, pattern.replaceAll("\\{}", ticketId)));
    }
}
