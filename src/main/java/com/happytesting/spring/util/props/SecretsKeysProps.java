package com.happytesting.spring.util.props;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "happytesting.secrets.key")
public class SecretsKeysProps {

    private String snowflakeConnection;
    private String oracleConnection;
    private String salesforceSigningKey;
}
