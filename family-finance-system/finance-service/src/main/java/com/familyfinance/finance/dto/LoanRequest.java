package com.familyfinance.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class LoanRequest {

    @NotBlank(message = "loanType is required")
    private String loanType;

    private String description;

    @NotNull(message = "principalAmount is required")
    @DecimalMin(value = "0.01", message = "principalAmount must be greater than 0")
    private BigDecimal principalAmount;

    @NotNull(message = "interestRatePercent is required")
    @DecimalMin(value = "0.0", message = "interestRatePercent cannot be negative")
    private BigDecimal interestRatePercent;

    @NotBlank(message = "repaymentFrequency is required (WEEKLY or MONTHLY)")
    private String repaymentFrequency;

    @NotNull(message = "tenureMonths is required - how long you'll take to pay it off")
    @jakarta.validation.constraints.Min(value = 1, message = "tenureMonths must be at least 1")
    private Integer tenureMonths;

    // Defaults to today if omitted
    private LocalDate startDate;

    @NotNull(message = "familyId is required")
    private Long familyId;

    private Long familyMemberId;
    private String familyMemberName;
}
