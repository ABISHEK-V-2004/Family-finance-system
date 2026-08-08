package com.familyfinance.finance.repository;

import com.familyfinance.finance.entity.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanPaymentRepository extends JpaRepository<LoanPayment, Long> {
    List<LoanPayment> findByLoanIdOrderByPaidAtDesc(Long loanId);
}
