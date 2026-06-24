package org.codewithkrishna.shopwise.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_cache")
public class SearchCache {

    @Id
    private String query;

    @Column(columnDefinition = "TEXT")
    private String responseJson;

    private LocalDateTime cachedAt;

    public SearchCache() {}

    public SearchCache(
            String query,
            String responseJson,
            LocalDateTime cachedAt
    ) {
        this.query = query;
        this.responseJson = responseJson;
        this.cachedAt = cachedAt;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getResponseJson() {
        return responseJson;
    }

    public void setResponseJson(String responseJson) {
        this.responseJson = responseJson;
    }

    public LocalDateTime getCachedAt() {
        return cachedAt;
    }

    public void setCachedAt(LocalDateTime cachedAt) {
        this.cachedAt = cachedAt;
    }

    // getters setters
}