package com.happytesting.rest.client.service;

import java.io.IOException;
import java.util.Map;

import com.happytesting.rest.client.controller.ActuatorController;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import retrofit2.Response;

@Service
@RequiredArgsConstructor
public class ActuatorService {

    private final ActuatorController actuatorController;

    @SneakyThrows(IOException.class)
    public Response<Map<String, String>> healthStatus() {
        return actuatorController.health().execute();
    }
}
