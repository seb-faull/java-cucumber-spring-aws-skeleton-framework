package com.happytesting.aws.client.lambda.error;

public interface BaseErrorCodeType {

    String getDescription();

    String getCode();

    default String getFullDescription() {
        return "%s - %s".formatted(this.getCode(), this.getDescription());
    }
}
