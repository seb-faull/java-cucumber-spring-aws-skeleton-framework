package com.happytesting.rest.client.model;

import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic wrapper class used as a default successful response format in PPL Usage Hub application interface.
 * Provides a standardized structure for paginated responses containing a list of items and pagination information.
 *
 * @param <T> the type of elements contained in the response content list
 */
@Data
@NoArgsConstructor
public class PaginatedResponse<T> {

    private List<T> content;
    private Pagination page;

    @JsonIgnore
    public Integer getPaginationTotalElements() {
        return Optional.ofNullable(this.page)
                .map(Pagination::getTotalElements)
                .orElse(null);
    }

    @JsonIgnore
    public Integer getPaginationSize() {
        return Optional.ofNullable(this.page)
                .map(Pagination::getSize)
                .orElse(null);
    }
}
