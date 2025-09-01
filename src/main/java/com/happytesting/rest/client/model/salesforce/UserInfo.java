package com.happytesting.rest.client.model.salesforce;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserInfo {

    private String userId;
    private String organizationId;
    private String preferredUsername;
    private String name;
    private String email;
    private String userType;
    private boolean active;
    private boolean emailVerified;
    private Map<String, Boolean> customPermissions;
    private Map<String, Boolean> customAttributes;
}
