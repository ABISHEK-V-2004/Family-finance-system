package com.familyfinance.report.repository;

import com.familyfinance.report.entity.FinanceSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinanceSummaryRepository extends JpaRepository<FinanceSummary, Long> {
    List<FinanceSummary> findByFamilyId(Long familyId);
}
