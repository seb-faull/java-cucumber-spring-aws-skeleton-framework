package com.happytesting.aws.client.glue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.glue.GlueClient;

@Configuration
public class GlueConfig {

    @Bean
    public GlueClient glueClient(AwsCredentialsProvider credentialsProvider) {
        return GlueClient.builder()
                .credentialsProvider(credentialsProvider)
                .build();
    }
}
