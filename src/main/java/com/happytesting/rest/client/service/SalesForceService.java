package com.happytesting.rest.client.service;

import java.io.IOException;

import com.happytesting.core.utils.JwtUtils;
import com.happytesting.rest.client.controller.SalesForceController;
import com.happytesting.rest.client.model.salesforce.OAuthToken;
import com.happytesting.rest.client.model.salesforce.UserInfo;
import com.happytesting.rest.retrofit.config.auth.sessions.AuthorizationSession;
import com.happytesting.rest.retrofit.config.auth.user.UserDetails;
import com.happytesting.spring.util.props.UserManager;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import retrofit2.Response;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesForceService {

    public static final String GRANT_TYPE_JWT_BEARER = "urn:ietf:params:oauth:grant-type:jwt-bearer";

    @Value("${happytesting.rest.sales-force.client-id}")
    private String clientId;

    @Value("${happytesting.rest.sales-force.base-url}")
    private String salesForceBaseUrl;

    private final UserManager userManager;
    private final SalesForceController salesForceController;
    private final SecretValueProvider secretValueProvider;

    @SneakyThrows(Exception.class)
    public Response<OAuthToken> authorize(String username) {
        log.info("Sending Authorization request for user '{}' to Sales Force", username);
        var assertionToken = JwtUtils.createSignedJwt(
                clientId,
                username,
                salesForceBaseUrl,
                JwtUtils.generatePrivateKey(secretValueProvider.getSalesforcePrivateKey().getKey())
        );

        Response<OAuthToken> response = salesForceController.oAuth2Token(GRANT_TYPE_JWT_BEARER, assertionToken).execute();
        if (response.isSuccessful() && response.body() != null) {
            AuthorizationSession.getInstance().setToken(response.body().getAccessToken());
        }

        return response;
    }

    public Response<OAuthToken> authorize() {
        UserDetails defaultUser = userManager.getDefaultUser();
        return this.authorize(defaultUser.getUsername());
    }

    @SneakyThrows(IOException.class)
    public Response<UserInfo> getUserInfo() {
        log.info("Sending User Info request to Sales Force");
        String authorizationHeader = AuthorizationSession.getInstance().getToken();
        return salesForceController.userInfo(authorizationHeader).execute();
    }
}
