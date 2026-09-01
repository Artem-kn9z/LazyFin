package ru.chernjakov.service.impl;

import org.springframework.stereotype.Service;
import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.repository.AppUserRepository;
import ru.chernjakov.repository.FinanceOperationRepository;
import ru.chernjakov.service.FinanceOperationService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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
        return financeOperationRepository.calculateBalanceByAppUserId(appUserId);
    }

    @Override
    public Optional<FinanceOperation> findByIdForUser(Long operationId, Long appUserId) {
        return financeOperationRepository.findById(operationId)
                .filter(op -> op.getAppUser() != null && appUserId.equals(op.getAppUser().getId()));
    }

    @Override
    public boolean updateCategory(Long operationId, Long appUserId, String category) {
        var optional = findByIdForUser(operationId, appUserId);
        if (optional.isEmpty()) {
            return false;
        }
        var operation = optional.get();
        operation.setCategory(category);
        financeOperationRepository.save(operation);
        return true;
    }

    @Override
    public boolean deleteOperation(Long operationId, Long appUserId) {
        var optional = findByIdForUser(operationId, appUserId);
        if (optional.isEmpty()) {
            return false;
        }
        financeOperationRepository.delete(optional.get());
        return true;
    }
}
