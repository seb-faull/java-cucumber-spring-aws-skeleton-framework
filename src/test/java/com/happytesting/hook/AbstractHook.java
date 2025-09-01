package com.happytesting.hook;

import com.happytesting.core.context.ScenarioContext;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class AbstractHook {

    @Autowired
    protected ScenarioContext scenarioContext;
}
