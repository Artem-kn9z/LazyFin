package ru.chernjakov.service.impl;

import org.springframework.stereotype.Service;
import ru.chernjakov.entity.AppUser;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.service.FinanceOperationService;
import ru.chernjakov.service.FinanceService;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class FinanceServiceImpl implements FinanceService {
    private final FinanceOperationService financeOperationService;

    public FinanceServiceImpl(FinanceOperationService financeOperationService) {
        this.financeOperationService = financeOperationService;
    }

    @Override
    public String handleText(AppUser appUser, String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        var trimmed = text.trim();

        if ("Баланс".equalsIgnoreCase(trimmed)) {
            var balance = financeOperationService.getBalance(appUser.getId());
            return "Баланс: " + balance.toPlainString();
        }

        if ("Доход".equalsIgnoreCase(trimmed) || "Расход".equalsIgnoreCase(trimmed)) {
            return "Укажите сумму в одном сообщении, например:\n• «Доход 150» или «150 фриланс»\n• «Расход 100 продукты» или «-100 кофе»";
        }

        var parts = trimmed.split("\\s+", 3);

        var fastAmount = parseAmount(parts[0]);
        if (fastAmount.isPresent()) {
            var amount = fastAmount.get();
            var type = amount.compareTo(BigDecimal.ZERO) < 0 ? OperationType.EXPENSE : OperationType.INCOME;
            var description = extractDescription(parts, 1);
            return saveOperation(appUser, type, amount.abs(), description);
        }

        if (parts.length >= 2) {
            if ("Доход".equalsIgnoreCase(parts[0])) {
                return parseAndSave(appUser, OperationType.INCOME, parts[1], extractDescription(parts, 2),
                        "Не удалось разобрать сумму дохода. Пример: «Доход 250.50»");
            }
            if ("Расход".equalsIgnoreCase(parts[0])) {
                return parseAndSave(appUser, OperationType.EXPENSE, parts[1], extractDescription(parts, 2),
                        "Не удалось разобрать сумму расхода. Пример: «Расход 99.90 кофе»");
            }
        }

        return null;
    }

    private String parseAndSave(AppUser appUser, OperationType type, String rawAmount, String description, String errorMsg) {
        var amountOpt = parseAmount(rawAmount);
        if (amountOpt.isEmpty()) {
            return errorMsg;
        }

        var amount = amountOpt.get().abs();
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return "Сумма операции должна быть больше 0.";
        }

        return saveOperation(appUser, type, amount, description);
    }

    private String saveOperation(AppUser appUser, OperationType type, BigDecimal amount, String description) {
        var operation = financeOperationService.createOperation(appUser.getId(), type, amount, null, description);
        var balance = financeOperationService.getBalance(appUser.getId());
        if (operation == null) {
            return "Не удалось сохранить операцию. Попробуйте позже.";
        }

        var prefix = (type == OperationType.INCOME) ? "🟢 Доход записан: +" : "🔴 Расход записан: -";
        return prefix + amount.toPlainString() + (description != null ? " (" + description + ")" : "")
                + "\n Ваш Баланс: " + balance.toPlainString();
    }

    private Optional<BigDecimal> parseAmount(String input) {
        try {
            var normalized = input.replace(',', '.');
            return Optional.of(new BigDecimal(normalized));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String extractDescription(String[] parts, int startIndex) {
        if (parts.length <= startIndex) {
            return null;
        }
        return String.join(" ", java.util.Arrays.copyOfRange(parts, startIndex, parts.length));
    }
}
