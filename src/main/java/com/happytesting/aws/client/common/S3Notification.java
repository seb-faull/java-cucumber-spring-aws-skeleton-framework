package com.happytesting.aws.client.common;

import java.util.List;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotification;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotificationRecord;

@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
public class S3Notification extends S3EventNotification {

    public S3Notification(List<S3EventNotificationRecord> records) {
        super(records);
    }
}
