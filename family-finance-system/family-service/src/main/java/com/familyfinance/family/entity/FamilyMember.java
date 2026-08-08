package com.familyfinance.family.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "family_members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilyMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String relationship; // e.g. Father, Mother, Child

    private Integer age;

    @Column(nullable = false)
    private Long familyId;

    // Owning user's id, taken from the X-User-Id header set by the gateway's JWT filter
    private Long createdByUserId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
