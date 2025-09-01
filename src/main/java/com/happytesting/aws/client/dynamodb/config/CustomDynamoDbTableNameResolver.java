package com.happytesting.aws.client.dynamodb.config;

import io.awspring.cloud.autoconfigure.dynamodb.DynamoDbProperties;
import io.awspring.cloud.dynamodb.DefaultDynamoDbTableNameResolver;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.Assert;

public class CustomDynamoDbTableNameResolver extends DefaultDynamoDbTableNameResolver {

    private final String envPrefix;

    public CustomDynamoDbTableNameResolver(DynamoDbProperties dynamoDbProperties) {
        super(dynamoDbProperties.getTablePrefix(), dynamoDbProperties.getTableSuffix());

        this.envPrefix = StringUtils.defaultIfBlank(dynamoDbProperties.getTablePrefix(), StringUtils.EMPTY);
    }

    @Override
    @NonNull
    public String resolve(@NonNull Class clazz) {

        DynamoDbTableName tableAnnotation = AnnotationUtils.findAnnotation(clazz, DynamoDbTableName.class);
        Assert.notNull(tableAnnotation, "tableAnnotation is required");

        return String.join("-", tableAnnotation.prefix(), tableAnnotation.version(), envPrefix, tableAnnotation.name());
    }
}
