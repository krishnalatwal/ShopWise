package org.codewithkrishna.shopwise.service;

import com.google.gson.Gson;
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
import org.codewithkrishna.shopwise.entity.SearchCache;
import org.codewithkrishna.shopwise.repository.SearchCacheRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchService {

    private final SearchCacheRepository cacheRepository;
    private final Gson gson = new Gson();

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final SearchHistoryRepository repository;
    private final GroqService groqService;

    public SearchService(
            SearchCacheRepository cacheRepository,
            SearchHistoryRepository repository,
            GroqService groqService
    ) {
        this.cacheRepository = cacheRepository;
        this.repository = repository;
        this.groqService = groqService;
    }

    @Transactional
    public SearchResponse search(String query) {

        query = query
                .trim()
                .toLowerCase()
                .replaceAll("\\s+", " ");

        log.info("Incoming query: {}", query);

        // Fetch AI recommendations from Groq
        SearchCache cache =
                cacheRepository.findById(query)
                        .orElse(null);

        if (cache != null && cache.getCachedAt().isAfter(LocalDateTime.now().minusDays(7))){

            log.info(
                    "Cache hit for query: {}",
                    query
            );

            return gson.fromJson(
                    cache.getResponseJson(),
                    SearchResponse.class
            );
        }

        log.info(
                "Cache miss for query: {}",
                query
        );

        SearchResponse response =
                groqService.getRecommendations(query);
        String responseJson =
                gson.toJson(response);

        SearchCache searchCache =
                new SearchCache();

        searchCache.setQuery(query);
        searchCache.setResponseJson(responseJson);
        searchCache.setCachedAt(
                LocalDateTime.now()
        );

        cacheRepository.save(searchCache);

        log.info(
                "Cached response for query: {}",
                query
        );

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
