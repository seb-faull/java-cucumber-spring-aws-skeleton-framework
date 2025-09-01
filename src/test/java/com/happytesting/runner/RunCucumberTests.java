package com.happytesting.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        glue = {"com.happytesting.hook",
                "com.happytesting.stepdefs"
        },
        features = "src/test/resources/features",
        tags = "not @ignore",
        plugin = {
                "json:target/logs/cucumber/cucumber.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm",
                "com.happytesting.core.context.plugins.CucumberExecutionListener",
                "com.happytesting.core.context.plugins.DataGenerationListener",
        })
public class RunCucumberTests extends AbstractTestNGCucumberTests {
}
