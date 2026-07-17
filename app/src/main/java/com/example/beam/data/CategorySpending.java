package com.example.beam.data;

public class CategorySpending {
    public String category;
    public double total;

    public CategorySpending(String category, double total) {
        this.category = category;
        this.total = total;
    }

    public double getTotal() {
        return total;
    }

    public String getCategory() {
        return category;
    }
}