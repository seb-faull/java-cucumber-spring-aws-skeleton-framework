package com.happytesting.rest.client.model.salesforce;

import java.time.Instant;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(force = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class OAuthToken {

    private String id;
    private String accessToken;
    private String idToken;
    private String signature;
    private String instanceUrl;
    private String scope;
    private String tokenType;
    private String tokenFormat;
    private Instant issuedAt;

}
