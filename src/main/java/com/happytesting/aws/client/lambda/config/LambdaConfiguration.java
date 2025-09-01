package com.happytesting.aws.client.lambda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.lambda.LambdaClient;

@Configuration
public class LambdaConfiguration {

    @Bean
    public LambdaClient lambdaClient(AwsCredentialsProvider credentialsProvider) {
        return LambdaClient.builder()
                .credentialsProvider(credentialsProvider)
                .build();
    }
}
