package com.happytesting.generator;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;

@EnableAutoConfiguration
@SpringBootTest(classes = SpringConfig.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class AbstractTestSpringContext extends AbstractTestNGSpringContextTests {}
