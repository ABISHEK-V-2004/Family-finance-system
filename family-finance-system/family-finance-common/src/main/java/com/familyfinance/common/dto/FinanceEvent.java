package com.familyfinance.common.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/** Published to Kafka by finance-service; consumed by report-service. */
public class FinanceEvent implements Serializable {
    private Long itemId;
    private Long familyId;
    private String type; // LOAN, SAVING, PAWN_GOLD
    private BigDecimal amount;

    public FinanceEvent() {}

    public FinanceEvent(Long itemId, Long familyId, String type, BigDecimal amount) {
        this.itemId = itemId;
        this.familyId = familyId;
        this.type = type;
        this.amount = amount;
    }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getFamilyId() { return familyId; }
    public void setFamilyId(Long familyId) { this.familyId = familyId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
