package org.codewithkrishna.shopwise.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ProductRecommendation {

    private String name;
    private String price;
    private String store;
    private List<String> pros;
    private List<String> cons;
    private String rating;
    private String description;

    public ProductRecommendation() {
    }

    public ProductRecommendation(String name, String price, String store, List<String> pros, List<String> cons, String rating, String description) {
        this.name = name;
        this.price = price;
        this.store = store;
        this.pros = pros;
        this.cons = cons;
        this.rating = rating;
        this.description = description;
    }
}
