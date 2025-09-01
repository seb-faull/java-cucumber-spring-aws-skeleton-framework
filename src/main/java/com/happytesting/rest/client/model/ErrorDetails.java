package com.happytesting.rest.client.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorDetails {
    private String message;
    private String field;
    private String queryParam;
    private String rejectedValue;
}
