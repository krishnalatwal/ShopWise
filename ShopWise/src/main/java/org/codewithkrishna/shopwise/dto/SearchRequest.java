package org.codewithkrishna.shopwise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SearchRequest {

    @NotNull(message = "Query cannot be null")
    @NotBlank(message = "Query cannot be blank")
    @Size(min = 2, message = "Query must be at least 2 characters long")
    private String query;

    public SearchRequest(String query) {
        this.query = query;
    }

    public SearchRequest() {
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
