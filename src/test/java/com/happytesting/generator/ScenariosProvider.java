package com.happytesting.generator;

import org.testng.annotations.DataProvider;

public class ScenariosProvider {
    @DataProvider
    public Object[] dataInputPerScenario() {
        return new Object[] {
                ScenarioData.of(
                        "10_000 matched aggregates"
                ),
                //                ScenarioData.of(
                //                        "40_000 aggregates",
                //                        new DataSetParams(100, 20, 10, true), // 20_000
                //                        new DataSetParams(100, 20, 10, false) // 20_000
                //                ),
                //                // Quite ambitions -> for current logic can do only max 40_000 aggregates with minimal data lose
                //                // cause: creation of usage and recording aggregates through Java Dynamo DB REST API
                //                // shared between the entire system, causing a bottleneck
                //                ScenarioData.of(
                //                        "1_000_000 aggregates",
                //                        new DataSetParams(1000, 10, 100, true) // 1_000_000
                //                ),
        };
    }
}
