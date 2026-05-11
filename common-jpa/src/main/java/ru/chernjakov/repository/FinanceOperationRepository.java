package ru.chernjakov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.chernjakov.entity.FinanceOperation;

import java.util.List;

public interface FinanceOperationRepository extends JpaRepository<FinanceOperation, Long> {
    List<FinanceOperation> findAllByAppUserIdOrderByCreatedAtDesc(Long appUserId);
}
