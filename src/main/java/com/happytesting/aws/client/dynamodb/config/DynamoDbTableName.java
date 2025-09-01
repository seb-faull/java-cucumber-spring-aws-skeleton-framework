package com.happytesting.aws.client.dynamodb.config;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DynamoDbTableName {


    /**
     * Specifies the actual name of the DynamoDB table.
     *
     * @return The name of the DynamoDB table as a string.
     */
    String name();

    /**
     * Specifies the domain prefix of the DynamoDB table name leading to the version and environment.
     * e.g. foobar
     *
     * @return The prefix value of the DynamoDB table name.
     */
    String prefix();

    /**
     * Specifies the version of the DynamoDB table.
     *
     * @return The version of the DynamoDB table as a string. Default value is "v1".
     */
    String version() default "v1";
}
