package org.codewithkrishna.shopwise.dto;

import java.util.List;


public class SearchResponse {

    private List<ProductRecommendation> products;

    public SearchResponse() {
    }

    public List<ProductRecommendation> getProducts() {
        return products;
    }

    public void setProducts(List<ProductRecommendation> products) {
        this.products = products;
    }

    public SearchResponse(List<ProductRecommendation> products) {
        this.products = products;
    }
}
