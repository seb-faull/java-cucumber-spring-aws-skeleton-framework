package com.happytesting.hook;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;

@CucumberContextConfiguration
@EnableAutoConfiguration
@SpringBootTest(classes = SpringConfig.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class CucumberSpringTestContext extends AbstractTestNGSpringContextTests {}
