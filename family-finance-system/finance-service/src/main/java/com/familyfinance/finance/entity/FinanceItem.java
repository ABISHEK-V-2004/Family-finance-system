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
@Table(name = "finance_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FinanceItemType type;

    @Column(nullable = false)
    private BigDecimal amount;

    private String description;

    private String status; // e.g. ACTIVE, CLOSED, REDEEMED

    @Column(nullable = false)
    private Long familyId;

    // Which family member this loan/saving/pawn-gold entry belongs to.
    private Long familyMemberId;
    private String familyMemberName;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
