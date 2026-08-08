package com.familyfinance.transaction.repository;

import com.familyfinance.transaction.entity.Transaction;
import com.familyfinance.transaction.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByType(TransactionType type);
    List<Transaction> findByFamilyIdAndType(Long familyId, TransactionType type);
}
