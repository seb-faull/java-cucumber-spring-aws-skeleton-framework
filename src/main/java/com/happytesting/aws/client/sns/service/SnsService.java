package com.happytesting.aws.client.sns.service;

import io.awspring.cloud.sns.core.SnsTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SnsService {

    private final SnsTemplate snsTemplate;
    private final SnsTopicsProps topics;

    public void sendMatchResult(final String matchResult) {
        snsTemplate.convertAndSend(topics.getUsageMatchEtlNotification(), matchResult);
    }
}
