package com.happytesting.rest.client.controller;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;

public interface ActuatorController {

    @GET("actuator/health")
    @Headers("Accept: application/vnd.spring-boot.actuator.v3+json")
    Call<Map<String, String>> health();
}
