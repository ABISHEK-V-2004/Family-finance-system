package com.familyfinance.transaction.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private BigDecimal amount;

    private String category;

    private String description;

    @Column(nullable = false)
    private Long familyId;

    // Which family member this income/expense belongs to (e.g. "whose salary").
    // Nullable - older rows or entries not tied to a specific member are fine.
    private Long familyMemberId;
    private String familyMemberName;

    private Long createdByUserId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
