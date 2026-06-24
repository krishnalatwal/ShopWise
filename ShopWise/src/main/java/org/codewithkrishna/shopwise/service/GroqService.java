package org.codewithkrishna.shopwise.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.codewithkrishna.shopwise.config.GroqConfig;
import org.codewithkrishna.shopwise.dto.SearchResponse;
import org.codewithkrishna.shopwise.dto.groq.GroqRequest;
import org.codewithkrishna.shopwise.dto.groq.GroqResponse;
import org.codewithkrishna.shopwise.exception.AiProviderException;
import org.codewithkrishna.shopwise.exception.JsonParsingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GroqService {

    private static final Logger log = LoggerFactory.getLogger(GroqService.class);

    private final RestClient restClient;
    private final GroqConfig groqConfig;
    private final ObjectMapper objectMapper;

    public GroqService(RestClient restClient, GroqConfig groqConfig, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.groqConfig = groqConfig;
        this.objectMapper = objectMapper;
    }

    public SearchResponse getRecommendations(String query) {
        log.info("Groq request start for query: {}", query);

        String prompt = buildPrompt(query);
        GroqRequest requestPayload = new GroqRequest(groqConfig.getModelName(), prompt, 0.3);

        GroqResponse response;
        try {
            response = restClient.post()
                    .uri(groqConfig.getApiUrl())
                    .body(requestPayload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, resp) -> {
                        String errMsg = String.format("Groq API error status code: %s", resp.getStatusCode());
                        log.error("Groq request failure: {}", errMsg);
                        throw new AiProviderException(errMsg);
                    })
                    .body(GroqResponse.class);
        } catch (Exception ex) {
            log.error("Groq request failure for query '{}': {}", query, ex.getMessage(), ex);
            if (ex instanceof AiProviderException) {
                throw (AiProviderException) ex;
            }
            throw new AiProviderException("Failed to communicate with Groq API", ex);
        }

        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            String errMsg = "Empty response or no choices returned from Groq API";
            log.error("Groq request failure: {}", errMsg);
            throw new AiProviderException(errMsg);
        }

        GroqResponse.Choice choice = response.getChoices().getFirst();
        if (choice.getMessage() == null || choice.getMessage().getContent() == null) {
            String errMsg = "No message content found in Groq API response choice";
            log.error("Groq request failure: {}", errMsg);
            throw new AiProviderException(errMsg);
        }

        String rawContent = choice.getMessage().getContent();
        if (rawContent == null || rawContent.isBlank()) {
            String errMsg = "Empty content block inside Groq API response choice message";
            log.error("Groq request failure: {}", errMsg);
            throw new AiProviderException(errMsg);
        }

        log.info("Groq response success for query: {}", query);

        String cleanedJson = cleanJson(rawContent);
        try {
            return objectMapper.readValue(cleanedJson, SearchResponse.class);
        } catch (Exception e) {
            log.error("JSON parsing failure from Groq API content for query '{}': {}", query, e.getMessage(), e);
            throw new JsonParsingException("Could not parse the Groq recommendation response content as SearchResponse DTO", e);
        }
    }

    private String buildPrompt(String query) {
        return String.format("""
                You are a professional shopping assistant. Recommend 2 to 4 real, currently available products matching the search query: "%s".
                Ensure you only recommend real products with accurate details.
                
                You MUST return the recommendations strictly in valid JSON format.
                Do NOT wrap the response in markdown code block syntax (like ```json ... ```).
                Do NOT include any introduction, conversational filler, explanations, or text outside the JSON structure.
                
                The response must perfectly match the following JSON schema:
                {
                  "products": [
                    {
                      "name": "Exact Product Name",
                      "price": "Approximate Price with currency symbol (e.g. ₹69990 or ₹10000)",
                      "store": "Name of the prominent store selling it (e.g., Amazon, Flipkart, etc.)",
                      "description": "2-3 sentence explanation of the product and who it is best for",
                      "pros": ["Pro point 1", "Pro point 2"],
                      "cons": ["Con point 1", "Con point 2"],
                      "rating": "Product rating on a scale of 5.0 (e.g. 4.3)"
                    }
                  ]
                }
                """, query);
    }

    private String cleanJson(String response) {
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }
}
