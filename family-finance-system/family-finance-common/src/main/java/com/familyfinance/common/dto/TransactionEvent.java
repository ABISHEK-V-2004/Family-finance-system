package com.familyfinance.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/** Published to Kafka by transaction-service; consumed by report-service. */
public class TransactionEvent implements Serializable {
    private Long transactionId;
    private Long familyId;
    private String type; // INCOME, EXPENSE
    private BigDecimal amount;
    private String category;

    public TransactionEvent() {}

    public TransactionEvent(Long transactionId, Long familyId, String type, BigDecimal amount, String category) {
        this.transactionId = transactionId;
        this.familyId = familyId;
        this.type = type;
        this.amount = amount;
        this.category = category;
    }

    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }
    public Long getFamilyId() { return familyId; }
    public void setFamilyId(Long familyId) { this.familyId = familyId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
