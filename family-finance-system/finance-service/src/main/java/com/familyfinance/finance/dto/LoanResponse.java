package com.familyfinance.finance.dto;

import com.familyfinance.finance.entity.Loan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class LoanResponse {
    private Long id;
    private String loanType;
    private String description;
    private BigDecimal principalAmount;
    private BigDecimal interestRatePercent;
    private String repaymentFrequency;
    private BigDecimal outstandingPrincipal;
    private BigDecimal totalInterestPaid;
    private String status;
    private LocalDate startDate;
    private Long familyId;
    private Long familyMemberId;
    private String familyMemberName;
    private LocalDateTime createdAt;

    // Fixed EMI-style schedule, set once at creation
    private Integer tenureMonths;
    private Integer totalInstallments;
    private BigDecimal installmentAmount;
    private Integer installmentsPaid;
    private Integer remainingInstallments;

    // Computed, as-of-now
    private BigDecimal interestDueThisInstallment;
    private LocalDate nextDueDate;
    private BigDecimal percentPaidOff;

    public static LoanResponse from(Loan loan, BigDecimal interestDueThisInstallment, LocalDate nextDueDate) {
        BigDecimal paidOff = loan.getPrincipalAmount().compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : BigDecimal.ONE.subtract(
                        loan.getOutstandingPrincipal().divide(loan.getPrincipalAmount(), 4, RoundingMode.HALF_UP)
                ).multiply(BigDecimal.valueOf(100)).setScale(1, RoundingMode.HALF_UP);

        return LoanResponse.builder()
                .id(loan.getId())
                .loanType(loan.getLoanType())
                .description(loan.getDescription())
                .principalAmount(loan.getPrincipalAmount())
                .interestRatePercent(loan.getInterestRatePercent())
                .repaymentFrequency(loan.getRepaymentFrequency().name())
                .outstandingPrincipal(loan.getOutstandingPrincipal())
                .totalInterestPaid(loan.getTotalInterestPaid())
                .status(loan.getStatus())
                .startDate(loan.getStartDate())
                .familyId(loan.getFamilyId())
                .familyMemberId(loan.getFamilyMemberId())
                .familyMemberName(loan.getFamilyMemberName())
                .createdAt(loan.getCreatedAt())
                .tenureMonths(loan.getTenureMonths())
                .totalInstallments(loan.getTotalInstallments())
                .installmentAmount(loan.getInstallmentAmount())
                .installmentsPaid(loan.getInstallmentsPaid())
                .remainingInstallments(Math.max(0, loan.getTotalInstallments() - loan.getInstallmentsPaid()))
                .interestDueThisInstallment(interestDueThisInstallment)
                .nextDueDate(nextDueDate)
                .percentPaidOff(paidOff)
                .build();
    }
}
