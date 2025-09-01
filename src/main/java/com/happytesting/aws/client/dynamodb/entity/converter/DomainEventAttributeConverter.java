package com.happytesting.aws.client.dynamodb.entity.converter;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.EnumAttributeConverter;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class DomainEventAttributeConverter implements AttributeConverter<DomainEvent> {

    private final EnumAttributeConverter<DomainEvent> converter;

    public DomainEventAttributeConverter() {
        converter = EnumAttributeConverter.createWithNameAsKeys(DomainEvent.class);
    }

    @Override
    public AttributeValue transformFrom(DomainEvent input) {
        return converter.transformFrom(input);
    }

    @Override
    public DomainEvent transformTo(AttributeValue input) {
        return converter.transformTo(input);
    }

    @Override
    public EnhancedType<DomainEvent> type() {
        return converter.type();
    }

    @Override
    public AttributeValueType attributeValueType() {
        return converter.attributeValueType();
    }
}
