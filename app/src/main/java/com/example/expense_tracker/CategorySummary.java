package com.example.expense_tracker;

public class CategorySummary {
    private String categoryName;
    private double totalAmount;
    private int transactionCount;

    public CategorySummary(String categoryName, double totalAmount, int transactionCount) {
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.transactionCount = transactionCount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public void addAmount(double amount) {
        this.totalAmount += amount;
    }

    public void incrementCount() {
        this.transactionCount++;
    }
}
