package com.happytesting.aws.client.lambda.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PullTriggerResponse {
    private String status;
    private Long sendMessageCount;
    private Long failedMessageCount;
}
