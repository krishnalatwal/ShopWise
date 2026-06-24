package org.codewithkrishna.shopwise.controller;

import jakarta.validation.Valid;
import org.codewithkrishna.shopwise.dto.SearchHistoryDto;
import org.codewithkrishna.shopwise.dto.SearchRequest;
import org.codewithkrishna.shopwise.dto.SearchResponse;
import org.codewithkrishna.shopwise.service.SearchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class SearchController {

    private final SearchService service;

    public SearchController(SearchService service) {
        this.service = service;
    }

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request) {
        return service.search(request.getQuery());
    }

    @GetMapping("/history")
    public List<SearchHistoryDto> getHistory() {
        return service.getSearchHistory();
    }

    @DeleteMapping("/history/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHistoryItem(@PathVariable Long id) {
        service.deleteHistoryItem(id);
    }

    @DeleteMapping("/history")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearHistory() {
        service.clearHistory();
    }
}
