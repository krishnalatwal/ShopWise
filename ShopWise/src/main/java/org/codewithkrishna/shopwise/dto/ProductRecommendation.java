package org.codewithkrishna.shopwise.dto;

import java.util.List;

public class ProductRecommendation {

    private String name;
    private String price;
    private String store;
    private List<String> pros;
    private List<String> cons;
    private String rating;

    public ProductRecommendation() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getStore() {
        return store;
    }

    public void setStore(String store) {
        this.store = store;
    }

    public List<String> getPros() {
        return pros;
    }

    public void setPros(List<String> pros) {
        this.pros = pros;
    }

    public List<String> getCons() {
        return cons;
    }

    public void setCons(List<String> cons) {
        this.cons = cons;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public ProductRecommendation(String name, String price, String store, List<String> pros, List<String> cons, String rating) {
        this.name = name;
        this.price = price;
        this.store = store;
        this.pros = pros;
        this.cons = cons;
        this.rating = rating;
    }
}
