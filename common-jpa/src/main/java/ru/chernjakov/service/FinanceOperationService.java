package ru.chernjakov.service;

import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.OperationType;

import java.math.BigDecimal;
import java.util.List;

public interface FinanceOperationService {

    FinanceOperation createOperation(Long appUserId,
                                     OperationType type,
                                     BigDecimal amount,
                                     String category,
                                     String description);

    List<FinanceOperation> getUserOperations(Long appUserId);

    BigDecimal getBalance(Long appUserId);
}
