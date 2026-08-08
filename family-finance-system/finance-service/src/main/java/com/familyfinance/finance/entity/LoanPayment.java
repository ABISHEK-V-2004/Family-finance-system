package com.familyfinance.finance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long loanId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private BigDecimal principalPortion;

    @Column(nullable = false)
    private BigDecimal interestPortion;

    // Outstanding principal immediately after this payment was applied -
    // stored so payment history can show the balance trend without
    // recomputing it from scratch each time.
    @Column(nullable = false)
    private BigDecimal outstandingAfter;

    @Builder.Default
    private LocalDateTime paidAt = LocalDateTime.now();
}
