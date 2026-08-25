package ru.chernjakov.service.impl;

import org.springframework.stereotype.Service;
import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.repository.AppUserRepository;
import ru.chernjakov.repository.FinanceOperationRepository;
import ru.chernjakov.service.FinanceOperationService;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FinanceOperationServiceImpl implements FinanceOperationService {
    private final AppUserRepository appUserRepository;
    private final FinanceOperationRepository financeOperationRepository;

    public FinanceOperationServiceImpl(AppUserRepository appUserRepository,
                                       FinanceOperationRepository financeOperationRepository) {
        this.appUserRepository = appUserRepository;
        this.financeOperationRepository = financeOperationRepository;
    }

    @Override
    public FinanceOperation createOperation(Long appUserId,
                                            OperationType type,
                                            BigDecimal amount,
                                            String category,
                                            String description) {
        var appUser = appUserRepository.findById(appUserId).orElse(null);
        if (appUser == null) {
            return null;
        }

        var operation = FinanceOperation.builder()
                .appUser(appUser)
                .type(type)
                .amount(amount)
                .category(category)
                .description(description)
                .build();

        return financeOperationRepository.save(operation);
    }

    @Override
    public List<FinanceOperation> getUserOperations(Long appUserId) {
        return financeOperationRepository.findAllByAppUserIdOrderByCreatedAtDesc(appUserId);
    }

    @Override
    public BigDecimal getBalance(Long appUserId) {
        BigDecimal balance = BigDecimal.ZERO;
        BigDecimal balance1 = financeOperationRepository.calculateBalanceByAppUserId(appUserId);
        for (FinanceOperation op : financeOperationRepository.findAllByAppUserIdOrderByCreatedAtDesc(appUserId)) {
            if (op.getType() == OperationType.INCOME) {
                balance = balance.add(op.getAmount());
            } else {
                balance = balance.subtract(op.getAmount());
            }
        }
        return balance1;
    }
}
