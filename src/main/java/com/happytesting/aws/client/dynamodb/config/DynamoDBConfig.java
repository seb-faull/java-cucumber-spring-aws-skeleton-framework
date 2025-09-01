package com.happytesting.aws.client.dynamodb.config;

import io.awspring.cloud.autoconfigure.dynamodb.DynamoDbProperties;
import io.awspring.cloud.dynamodb.DynamoDbTableNameResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DynamoDBConfig {

    @Bean
    public DynamoDbTableNameResolver dynamoDbTableNameResolver(DynamoDbProperties properties) {
        return new CustomDynamoDbTableNameResolver(properties);
    }
}
