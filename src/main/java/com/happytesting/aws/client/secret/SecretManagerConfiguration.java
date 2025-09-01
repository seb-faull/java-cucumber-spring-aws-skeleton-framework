package com.happytesting.aws.client.secret;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;

@Configuration
public class SecretManagerConfiguration {

    @Bean
    @Primary
    public SecretsManagerClient secretsManagerClient(AwsCredentialsProvider credentialsProvider) {
        return SecretsManagerClient.builder()
                .credentialsProvider(credentialsProvider)
                .build();
    }
}
