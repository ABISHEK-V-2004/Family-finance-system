package com.familyfinance.report.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Denormalized read-model populated by consuming "finance-events" from
 * Kafka (published by finance-service). Same pattern as
 * TransactionSummary - keeps dashboard queries fast without a
 * synchronous call to finance-service.
 */
@Entity
@Table(name = "finance_summaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long itemId;
    private Long familyId;
    private String type; // LOAN, SAVING, PAWN_GOLD
    private BigDecimal amount;

    @Builder.Default
    private LocalDateTime recordedAt = LocalDateTime.now();
}
