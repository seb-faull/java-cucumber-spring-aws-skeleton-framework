package com.happytesting.hook;

import java.util.Optional;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assumptions;
import org.springframework.beans.factory.annotation.Value;

@RequiredArgsConstructor
public class GlobalHooks extends AbstractHook {

    private final SalesForceService salesForceService;

    @Value("${happytesting.env}")
    private String environment;

    @Before
    public void checkEnvironmentRestrictionAssumption(Scenario scenario) {
        Optional<String[]> allowedEnvs = scenario.getSourceTagNames().stream()
                .filter(tag -> tag.startsWith("@Env"))
                .findFirst()
                .map(tag -> StringUtils.substringAfter(tag, ":"))
                .map(StringUtils::trimToNull)
                .map(tagValue -> tagValue.split(","));

        allowedEnvs.ifPresent(envs -> Assumptions.assumeThat(environment)
                .as("Environment restriction for scenario: %s", scenario.getName())
                .isIn((Object[]) envs));
    }

    @Before("@RestApi and not @Authorization")
    public void authorize() {
        var session = AuthorizationSession.getInstance();
        if (session.isLoggedIn() && !session.isRemoveAuthPlaceholder()) {
            return;
        }
        salesForceService.authorize();
    }

    @After("@Authorization")
    public void afterAuthorizationScenarios() {
        AuthorizationSession.getInstance().setToken(REMOVE_AUTHORIZATION);
    }
}
