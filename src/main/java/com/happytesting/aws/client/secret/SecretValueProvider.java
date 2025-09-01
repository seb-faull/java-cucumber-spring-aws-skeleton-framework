package com.happytesting.aws.client.secret;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytesting.core.HappyTestingTestException;
import com.happytesting.spring.util.props.SecretsKeysProps;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.snowflake.client.jdbc.SnowflakeConnection;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
import software.amazon.awssdk.services.secretsmanager.model.ResourceNotFoundException;
import software.amazon.awssdk.services.secretsmanager.model.SecretsManagerException;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecretValueProvider {

    private final SecretsManagerClient secretsManagerClient;
    private final SecretsKeysProps secretsKeysProps;
    private final ObjectMapper objectMapper;
    private final Map<String, String> cachedSecrets = new ConcurrentHashMap<>() {};

    /**
     * Retrieves a secret, either from the cache or the AWS Secrets Manager.
     */
    @NonNull
    private String retrieveSecret(@NonNull String secretName) {
        return cachedSecrets.computeIfAbsent(secretName, this::fetchSecretFromAWS);
    }

    /**
     * Returns an Optional secret value. Handles exception scenarios and logs appropriately.
     */
    public Optional<String> getOptionalSecret(@NonNull String secretName) {
        try {
            return Optional.of(this.retrieveSecret(secretName));
        } catch (ResourceNotFoundException notFoundException) {
            log.warn("Secret not found: {}", secretName);
        } catch (SecretsManagerException secretsManagerException) {
            log.error("Failed to retrieve secret value", secretsManagerException);
        }
        return Optional.empty();
    }

    /**
     * Interacts with AWS Secrets Manager to fetch the secret value.
     */
    @NonNull
    private String fetchSecretFromAWS(String secretName) {
        GetSecretValueResponse secretResponse = secretsManagerClient.getSecretValue(builder -> builder.secretId(secretName).build());
        log.info("Successfully retrieved secret value for {}", secretName);
        return secretResponse.secretString();
    }

    @SneakyThrows
    public SnowflakeConnection getSnowflakeConnection() {
        String rawValue = this.getOptionalSecret(secretsKeysProps.getSnowflakeConnection())
                .orElseThrow(() -> new HappyTestingTestException("Unable to retrieve snowflake connection"));
        return objectMapper.readValue(rawValue, SnowflakeConnection.class);
    }

    @SneakyThrows
    public OracleConnection getOracleConnectionDetails() {
        String rawValue = this.getOptionalSecret(secretsKeysProps.getOracleConnection())
                .orElseThrow(() -> new HappyTestingTestException("Unable to retrieve oracle connection"));
        return objectMapper.readValue(rawValue, OracleConnection.class);
    }

    @SneakyThrows
    public SalesForceKey getSalesforcePrivateKey() {
        String rawValue = this.getOptionalSecret(secretsKeysProps.getSalesforceSigningKey())
                .orElseThrow(() -> new HappyTestingTestException("Unable to retrieve Salesforce signing key"));
        return objectMapper.readValue(rawValue, SalesForceKey.class);
    }

}
