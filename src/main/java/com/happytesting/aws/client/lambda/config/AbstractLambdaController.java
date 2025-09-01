package com.happytesting.aws.client.lambda.config;

import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.LOWER_CAMEL_CASE;
import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.UPPER_CAMEL_CASE;

import java.util.List;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytesting.core.HappyTestingTestException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

@Slf4j
public abstract class AbstractLambdaController {

    private final LambdaClient lambdaClient;
    protected final LambdaFunctionProps functionNames;
    private ObjectMapper upperCaseObjectMapper;
    private ObjectMapper lowerCaseObjectMapper;

    @Autowired
    protected AbstractLambdaController(LambdaClient lambdaClient, LambdaFunctionProps functionNames) {
        this.lambdaClient = lambdaClient;
        this.functionNames = functionNames;
    }

    @Autowired
    protected final void setUpperCaseObjectMapper(@Qualifier(UPPER_CAMEL_CASE) ObjectMapper upperCaseObjectMapper) {
        this.upperCaseObjectMapper = upperCaseObjectMapper;
    }

    @Autowired
    protected final void setLowerCaseObjectMapper(@Qualifier(LOWER_CAMEL_CASE) ObjectMapper objectMapper) {
        this.lowerCaseObjectMapper = objectMapper;
    }

    protected <T> SQSEvent.SQSMessage convertToMessage(T request) {
        return this.convertToMessage(request, false);
    }

    @SneakyThrows(JsonProcessingException.class)
    protected <T> SQSEvent.SQSMessage convertToMessage(T request, boolean isLowerCase) {
        ObjectMapper mapper = isLowerCase ? lowerCaseObjectMapper : upperCaseObjectMapper;
        String payload = mapper.writeValueAsString(request);
        return SQSMessageWrapper.of(payload);
    }

    @SneakyThrows(JsonProcessingException.class)
    protected InvokeResponse invokeLambdaWithSqsTrigger(String functionName, List<SQSEvent.SQSMessage> messages) {
        var sqsEvent = new SQSEvent() {{
            setRecords(messages);
        }};
        String sqsPayload = upperCaseObjectMapper.writeValueAsString(sqsEvent);

        var invokeRequest = InvokeRequest.builder()
                .functionName(functionName)
                .payload(SdkBytes.fromUtf8String(sqsPayload))
                .build();
        try {
            InvokeResponse response = lambdaClient.invoke(invokeRequest);
            log.debug("Lambda function [{}] invoked and received status code {}", functionName, response.statusCode());
            return response;
        } catch (Exception e) {
            throw new HappyTestingTestException(e);
        }
    }
}
