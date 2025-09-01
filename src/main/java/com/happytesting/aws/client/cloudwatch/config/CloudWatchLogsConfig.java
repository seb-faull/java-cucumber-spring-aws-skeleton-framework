package com.happytesting.aws.client.cloudwatch.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;

@Configuration
public class CloudWatchLogsConfig {

    @Bean
    public CloudWatchLogsClient cloudWatchLogsClient(AwsCredentialsProvider credentialsProvider) {
        return CloudWatchLogsClient.builder()
                .credentialsProvider(credentialsProvider)
                .build();
    }
}
