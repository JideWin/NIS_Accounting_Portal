package com.nis.portal.model;

import java.time.LocalDate;

public class Transaction {
    private int id;
    private int headId;
    private Integer accountId; // Can be null if not tied to a specific bank account yet
    private LocalDate transactionDate;
    private String payee;
    private String referenceNo;
    private double amount;
    private String purpose;
    private String transactionType; // "EXPENSE" or "INCOME"
    private boolean isDeleted;

    // Constructor for creating a new transaction before saving to DB
    public Transaction(int headId, LocalDate transactionDate, String payee, 
                       String referenceNo, double amount, String purpose) {
        this.headId = headId;
        this.transactionDate = transactionDate;
        this.payee = payee;
        this.referenceNo = referenceNo;
        this.amount = amount;
        this.purpose = purpose;
        this.transactionType = "EXPENSE"; // Defaulting to expense
        this.isDeleted = false;
    }

    // Full constructor for fetching from DB
    public Transaction(int id, int headId, Integer accountId, LocalDate transactionDate, 
                       String payee, String referenceNo, double amount, String purpose, 
                       String transactionType, boolean isDeleted) {
        this.id = id;
        this.headId = headId;
        this.accountId = accountId;
        this.transactionDate = transactionDate;
        this.payee = payee;
        this.referenceNo = referenceNo;
        this.amount = amount;
        this.purpose = purpose;
        this.transactionType = transactionType;
        this.isDeleted = isDeleted;
    }

    // Getters
    public int getId() { return id; }
    public int getHeadId() { return headId; }
    public Integer getAccountId() { return accountId; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public String getPayee() { return payee; }
    public String getReferenceNo() { return referenceNo; }
    public double getAmount() { return amount; }
    public String getPurpose() { return purpose; }
    public String getTransactionType() { return transactionType; }
    public boolean isDeleted() { return isDeleted; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setHeadId(int headId) { this.headId = headId; }
    public void setAccountId(Integer accountId) { this.accountId = accountId; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public void setPayee(String payee) { this.payee = payee; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    public void setDeleted(boolean isDeleted) { this.isDeleted = isDeleted; }
}