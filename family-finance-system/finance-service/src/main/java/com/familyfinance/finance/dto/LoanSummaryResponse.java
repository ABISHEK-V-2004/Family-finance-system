package com.familyfinance.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor
public class LoanSummaryResponse {
    private BigDecimal totalPrincipalBorrowed;
    private BigDecimal totalOutstanding;
    private BigDecimal totalInterestPaid;
    private int activeLoanCount;
    private int closedLoanCount;
}
