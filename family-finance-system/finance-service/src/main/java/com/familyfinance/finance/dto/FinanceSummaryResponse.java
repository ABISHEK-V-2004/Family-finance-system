package com.familyfinance.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

/** Savings and pawn-gold totals. Loan totals are separate - see LoanSummaryResponse. */
@Getter
@Builder
@AllArgsConstructor
public class FinanceSummaryResponse {
    private BigDecimal totalSaving;
    private BigDecimal totalPawnGold;
    private int savingCount;
    private int pawnGoldCount;
}
