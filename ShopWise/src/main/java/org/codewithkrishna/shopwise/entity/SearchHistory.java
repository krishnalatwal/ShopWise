package org.codewithkrishna.shopwise.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="search_history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private String query;

    private LocalDateTime searchedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public LocalDateTime getSearchedAt() {
        return searchedAt;
    }

    public void setSearchedAt(LocalDateTime searchedAt) {
        this.searchedAt = searchedAt;
    }

    public SearchHistory(Long id, String query, LocalDateTime searchedAt) {
        this.id = id;
        this.query = query;
        this.searchedAt = searchedAt;
    }

    public SearchHistory() {
    }
}
