package ru.chernjakov.service;

import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.OperationType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface FinanceOperationService {

    FinanceOperation createOperation(Long appUserId,
                                     OperationType type,
                                     BigDecimal amount,
                                     String category,
                                     String description);

    List<FinanceOperation> getUserOperations(Long appUserId);

    BigDecimal getBalance(Long appUserId);

    Optional<FinanceOperation> findByIdForUser(Long operationId, Long appUserId);

    boolean updateCategory(Long operationId, Long appUserId, String category);

    boolean deleteOperation(Long operationId, Long appUserId);
}
