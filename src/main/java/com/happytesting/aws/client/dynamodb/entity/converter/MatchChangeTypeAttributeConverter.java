package com.happytesting.aws.client.dynamodb.entity.converter;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.EnumAttributeConverter;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class MatchChangeTypeAttributeConverter implements AttributeConverter<MatchChangeType> {

    private final EnumAttributeConverter<MatchChangeType> converter;

    public MatchChangeTypeAttributeConverter() {
        this.converter = EnumAttributeConverter.create(MatchChangeType.class);
    }

    @Override
    public AttributeValue transformFrom(MatchChangeType input) {
        return converter.transformFrom(input);
    }

    @Override
    public MatchChangeType transformTo(AttributeValue input) {
        return converter.transformTo(input);
    }

    @Override
    public EnhancedType<MatchChangeType> type() {
        return converter.type();
    }

    @Override
    public AttributeValueType attributeValueType() {
        return converter.attributeValueType();
    }
}
