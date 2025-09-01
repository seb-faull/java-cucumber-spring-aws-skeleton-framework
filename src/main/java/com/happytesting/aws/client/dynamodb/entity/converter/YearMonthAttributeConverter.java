package com.happytesting.aws.client.dynamodb.entity.converter;

import java.time.YearMonth;

import com.happytesting.core.utils.DateTimeUtils;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class YearMonthAttributeConverter implements AttributeConverter<YearMonth> {


    @Override
    public AttributeValue transformFrom(YearMonth input) {
        return AttributeValue.fromS(input.format(DateTimeUtils.YEAR_MONTH_FORMATTER));
    }

    @Override
    public YearMonth transformTo(AttributeValue input) {
        return YearMonth.parse(input.s(), DateTimeUtils.YEAR_MONTH_FORMATTER);
    }

    @Override
    public EnhancedType<YearMonth> type() {
        return EnhancedType.of(YearMonth.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
