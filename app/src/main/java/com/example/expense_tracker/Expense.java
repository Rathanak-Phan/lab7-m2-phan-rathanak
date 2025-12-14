package com.example.expense_tracker;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Expense {
    private double amount; // Changed from String to double
    private String currency;
    private String category;
    private String remark;
    private Date createdDate;

    public Expense() {
        // Default constructor required for calls to DataSnapshot.getValue(Expense.class)
    }

    public Expense(double amount, String currency, String category, String remark) { // Changed from String to double
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.remark = remark;
    }

    public double getAmount() { // Changed return type
        return amount;
    }

    public void setAmount(double amount) { // Changed parameter type
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @ServerTimestamp
    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
}
