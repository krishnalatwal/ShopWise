package org.codewithkrishna.shopwise.service;

import org.codewithkrishna.shopwise.dto.SearchHistoryDto;
import org.codewithkrishna.shopwise.dto.SearchResponse;
import org.codewithkrishna.shopwise.entity.SearchHistory;
import org.codewithkrishna.shopwise.repository.SearchHistoryRepository;
import org.codewithkrishna.shopwise.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final SearchHistoryRepository repository;
    private final GroqService groqService;

    public SearchService(SearchHistoryRepository repository, GroqService groqService) {
        this.repository = repository;
        this.groqService = groqService;
    }

    @Transactional
    public SearchResponse search(String query) {
        log.info("Incoming query: {}", query);

        // Fetch AI recommendations from Groq
        SearchResponse response = groqService.getRecommendations(query);

        // Save history to the database after successful recommendation fetch
        SearchHistory history = new SearchHistory();
        history.setQuery(query);
        history.setSearchedAt(LocalDateTime.now());
        repository.save(history);
        log.info("Search history saved for query: '{}' with ID: {}", query, history.getId());

        return response;
    }

    @Transactional(readOnly = true)
    public List<SearchHistoryDto> getSearchHistory() {
        log.debug("Fetching search history logs");
        return repository.findAll(Sort.by(Sort.Direction.DESC, "searchedAt"))
                .stream()
                .map(entity -> new SearchHistoryDto(entity.getId(), entity.getQuery(), entity.getSearchedAt()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteHistoryItem(Long id) {
        log.info("Attempting to delete search history item with ID: {}", id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(String.format("Search history item with ID %d not found", id));
        }
        repository.deleteById(id);
        log.info("Deleted search history item with ID: {}", id);
    }

    @Transactional
    public void clearHistory() {
        log.info("Clearing all search history records");
        repository.deleteAll();
        log.info("All search history records cleared successfully");
    }
}
