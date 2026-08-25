package ru.chernjakov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.chernjakov.entity.FinanceOperation;

import java.math.BigDecimal;
import java.util.List;

public interface FinanceOperationRepository extends JpaRepository<FinanceOperation, Long> {
    @Query("SELECT COALESCE(SUM(CASE WHEN f.type = 'INCOME' THEN f.amount ELSE -f.amount END), 0) " +
            "FROM FinanceOperation f WHERE f.appUser.id = :appUserId")
    BigDecimal calculateBalanceByAppUserId(@Param("appUserId") Long appUserId);
    List<FinanceOperation> findAllByAppUserIdOrderByCreatedAtDesc(Long appUserId);
}
