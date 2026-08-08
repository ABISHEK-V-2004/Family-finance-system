package com.familyfinance.finance.repository;

import com.familyfinance.finance.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByFamilyId(Long familyId);
    List<Loan> findByFamilyIdAndStatus(Long familyId, String status);
}
