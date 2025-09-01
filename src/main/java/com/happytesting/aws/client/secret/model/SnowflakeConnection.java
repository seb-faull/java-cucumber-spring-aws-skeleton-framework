package com.happytesting.aws.client.secret.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SnowflakeConnection {
    private String username;
    private String key;
    private String passphrase;
    private String endpoint;
    private String account;
}
