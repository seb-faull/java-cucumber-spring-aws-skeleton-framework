package com.happytesting.rest.client.controller;

import com.happytesting.rest.client.model.salesforce.OAuthToken;
import com.happytesting.rest.client.model.salesforce.UserInfo;
import org.springframework.http.HttpHeaders;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface SalesForceController {

    @POST("services/oauth2/token")
    @FormUrlEncoded
    Call<OAuthToken> oAuth2Token(
            @Field(value = "grant_type", encoded = true) String grantType,
            @Field(value = "assertion", encoded = true) String assertion
    );

    @GET("services/oauth2/userinfo")
    Call<UserInfo> userInfo(@Header(HttpHeaders.AUTHORIZATION) String authorizationHeader);
}
