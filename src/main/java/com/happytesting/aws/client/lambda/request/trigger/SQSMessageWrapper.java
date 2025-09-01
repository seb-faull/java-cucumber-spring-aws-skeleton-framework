package com.happytesting.aws.client.lambda.request.trigger;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.LowerCamelCaseStrategy.class)
public class SQSMessageWrapper extends SQSEvent.SQSMessage {

    public static SQSMessageWrapper of(final String body) {
        return new SQSMessageWrapper(){{
            setBody(body);
        }};
    }
}
