package com.familyfinance.finance.repository;

import com.familyfinance.finance.entity.FinanceItem;
import com.familyfinance.finance.entity.FinanceItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface FinanceItemRepository extends JpaRepository<FinanceItem, Long> {

    List<FinanceItem> findByType(FinanceItemType type);

    List<FinanceItem> findByFamilyIdAndType(Long familyId, FinanceItemType type);

    List<FinanceItem> findByFamilyId(Long familyId);

    @Query("select coalesce(sum(f.amount), 0) from FinanceItem f where f.familyId = :familyId and f.type = :type")
    BigDecimal sumAmountByFamilyIdAndType(@Param("familyId") Long familyId, @Param("type") FinanceItemType type);
}
