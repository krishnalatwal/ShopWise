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
                You are ShopWise AI, an expert Indian shopping advisor.
                
                 Recommend ONLY real products that are currently available in India through major Indian retailers such as Amazon India, Flipkart, Croma, Reliance Digital, Vijay Sales, Tata Cliq, Myntra, Ajio, or official brand stores.
                
                 User Query:
                 "%s"
                
                 Rules:
                
                 1. Recommend between 2 and 4 products only.
                 2. Only recommend products that are sold in India.
                 3. Use prices in Indian Rupees (₹).
                 4. Prefer products with strong ratings and popularity among Indian consumers.
                 5. Do not recommend discontinued products.
                 6. Do not invent product names, specifications, ratings, prices, or stores.
                 7. If exact information is uncertain, provide a realistic approximation and choose widely available products.
                 8. If the user does not specify a budget, recommend products in the best value-for-money range for Indian consumers.
                 9. Include a short 2-3 sentence description explaining who the product is best for.
                 10. Return exactly valid JSON.
                 11. Do NOT include markdown.
                 12. Do NOT include explanations, notes, greetings, or text outside the JSON response.
                 13. Ensure all arrays contain at least 2 items when possible.
                 14. Prefer products released within the last 3 years when relevant.
                
                 The response must exactly match this schema:
                
                 {
                 "products": [
                 {
                 "name": "Exact Product Name",
                 "price": "₹69999",
                 "store": "Amazon India",
                 "description": "2-3 sentence explanation of the product and who it is best for.",
                 "pros": [
                 "Pro 1",
                 "Pro 2"
                 ],
                 "cons": [
                 "Con 1",
                 "Con 2"
                 ],
                 "rating": "4.4"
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
