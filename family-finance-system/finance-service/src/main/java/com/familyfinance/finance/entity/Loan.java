package com.familyfinance.finance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A single loan (bike, car, home, personal, ...) tracked with real
 * reducing-balance interest: interest accrues on whatever principal is
 * still outstanding, and each payment first clears accrued interest,
 * with the remainder reducing the principal - same mechanics as a real
 * bank loan, not just a flat "amount owed" counter.
 */
@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Free-text so any loan type works - "Bike Loan", "Car Loan", "Home Loan",
    // "Personal Loan", "Education Loan", "Other", etc.
    @Column(nullable = false)
    private String loanType;

    private String description;

    @Column(nullable = false)
    private BigDecimal principalAmount;

    // Annual interest rate as a percentage, e.g. 12.5 for 12.5% p.a.
    @Column(nullable = false)
    private BigDecimal interestRatePercent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepaymentFrequency repaymentFrequency;

    // How much principal is actually still owed - this is what goes down
    // as payments are made, NOT the same as principalAmount (the original
    // amount borrowed, which never changes).
    @Column(nullable = false)
    private BigDecimal outstandingPrincipal;

    // Fixed repayment schedule, computed once at loan creation - same
    // mechanics as a bank EMI: borrow for a set tenure, and the periodic
    // installment (principal + interest) is fixed for the life of the loan.
    @Column(nullable = false)
    private Integer tenureMonths;

    @Column(nullable = false)
    private Integer totalInstallments;

    @Column(nullable = false)
    private BigDecimal installmentAmount;

    @Builder.Default
    private Integer installmentsPaid = 0;

    @Builder.Default
    private BigDecimal totalInterestPaid = BigDecimal.ZERO;

    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, CLOSED

    @Column(nullable = false)
    private LocalDate startDate;

    // Interest has been accounted for up to this date - advances every
    // time a payment is recorded, so the next payment only accrues
    // interest for the days actually elapsed since then.
    @Column(nullable = false)
    private LocalDate lastAccrualDate;

    @Column(nullable = false)
    private Long familyId;

    private Long familyMemberId;
    private String familyMemberName;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
