package com.familyfinance.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransactionRequest {

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    private BigDecimal amount;

    private String category;

    private String description;

    @NotNull(message = "familyId is required")
    private Long familyId;

    // Optional - which family member this entry belongs to (e.g. whose salary,
    // whose grocery bill). The frontend already has the members list, so it
    // sends both id and name rather than requiring a second lookup here.
    private Long familyMemberId;
    private String familyMemberName;
}
