package com.happytesting.rest.client.model;

import java.time.ZonedDateTime;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponse {

    private Integer status;
    private ZonedDateTime timestamp;
    private String message;
    private String errorCode;
    private List<ErrorDetails> errors;
}
