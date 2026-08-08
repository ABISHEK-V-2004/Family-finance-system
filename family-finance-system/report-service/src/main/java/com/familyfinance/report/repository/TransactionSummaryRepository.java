package com.familyfinance.report.repository;

import com.familyfinance.report.entity.TransactionSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionSummaryRepository extends JpaRepository<TransactionSummary, Long> {
    List<TransactionSummary> findByFamilyId(Long familyId);
}
