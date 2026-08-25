package ru.chernjakov.service.impl;

import org.springframework.stereotype.Service;
import ru.chernjakov.entity.AppUser;
import ru.chernjakov.service.FinanceOperationService;
import ru.chernjakov.service.FinanceService;

@Service
public class FinanceServiceImpl implements FinanceService {
    private final FinanceOperationService financeOperationService;

    public FinanceServiceImpl(FinanceOperationService financeOperationService) {
        this.financeOperationService = financeOperationService;
    }

    public String financeOperationMain(AppUser appUser, String text){
        if(text == null) {
            return null;
        }

        var trimmed = text.trim();

        if("баланс".equalsIgnoreCase(trimmed)) {
            var balance = financeOperationService.getBalance(appUser.getId());
            return "Баланс: " + balance.toPlainString();
        }

        return trimmed;
    }
}
