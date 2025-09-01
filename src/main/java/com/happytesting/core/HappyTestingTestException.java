package com.happytesting.core;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HappyTestingTestException extends RuntimeException {

    public HappyTestingTestException(String message) {
        super(message);
        log.error("happytesting Test Exception occurred: {}", message);
    }

    public HappyTestingTestException(Throwable e) {
        super(e.getCause());
        log.error("happytesting Test Exception occurred: {}", e.getMessage());
    }
}
