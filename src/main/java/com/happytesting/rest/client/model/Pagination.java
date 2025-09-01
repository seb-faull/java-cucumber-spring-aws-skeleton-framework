package com.happytesting.rest.client.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Pagination {
    private Integer size;
    private Integer number;
    private Integer totalElements;
    private Integer totalPages;
}
