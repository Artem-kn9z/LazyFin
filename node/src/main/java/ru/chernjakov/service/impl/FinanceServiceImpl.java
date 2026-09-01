package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.message.MaybeInaccessibleMessage;
import ru.chernjakov.entity.AppUser;
import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.ExpenseCategory;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.service.FinanceOperationService;
import ru.chernjakov.service.FinanceService;
import ru.chernjakov.service.ProducerService;
import ru.chernjakov.service.view.BotViewFactory;
import ru.chernjakov.service.view.CallbackData;

import java.math.BigDecimal;
import java.util.Optional;

@Log4j
@Service
public class FinanceServiceImpl implements FinanceService {
    private final FinanceOperationService financeOperationService;
    private final BotViewFactory botViewFactory;
    private final ProducerService producerService;

    public FinanceServiceImpl(FinanceOperationService financeOperationService,
                              BotViewFactory botViewFactory,
                              ProducerService producerService) {
        this.financeOperationService = financeOperationService;
        this.botViewFactory = botViewFactory;
        this.producerService = producerService;
    }

    @Override
    public SendMessage handleText(AppUser appUser, Long chatId, String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        var trimmed = text.trim();

        if ("Баланс".equalsIgnoreCase(trimmed)) {
            var balance = financeOperationService.getBalance(appUser.getId());
            return botViewFactory.textMessage(chatId, "Баланс: " + balance.toPlainString() + " ₽");
        }

        if ("Доход".equalsIgnoreCase(trimmed) || "Расход".equalsIgnoreCase(trimmed)) {
            return botViewFactory.textMessage(chatId, """
                    Укажите сумму в одном сообщении, например:
                    • «Доход 150» или «150 фриланс»
                    • «Расход 100 продукты» или «-100 кофе»""");
        }

        var parts = trimmed.split("\\s+", 3);

        var fastAmount = parseAmount(parts[0]);
        if (fastAmount.isPresent()) {
            var amount = fastAmount.get();
            var type = amount.compareTo(BigDecimal.ZERO) < 0 ? OperationType.EXPENSE : OperationType.INCOME;
            var description = extractDescription(parts, 1);
            return saveAndBuildView(appUser, chatId, type, amount.abs(), description);
        }

        if (parts.length >= 2) {
            if ("Доход".equalsIgnoreCase(parts[0])) {
                return parseAndSave(appUser, chatId, OperationType.INCOME, parts[1], extractDescription(parts, 2),
                        "Не удалось разобрать сумму дохода. Пример: «Доход 250.50»");
            }
            if ("Расход".equalsIgnoreCase(parts[0])) {
                return parseAndSave(appUser, chatId, OperationType.EXPENSE, parts[1], extractDescription(parts, 2),
                        "Не удалось разобрать сумму расхода. Пример: «Расход 99.90 кофе»");
            }
        }

        return null;
    }

    @Override
    public void handleCallback(AppUser appUser, CallbackQuery callbackQuery) {
        var parsed = CallbackData.parse(callbackQuery.getData());
        if (parsed == null) {
            log.warn("Unknown callback data: " + callbackQuery.getData());
            return;
        }

        var message = asMessage(callbackQuery.getMessage());
        if (message == null) {
            log.warn("Callback without accessible message");
            return;
        }

        var chatId = message.getChatId();
        var messageId = message.getMessageId();

        if (parsed.isDelete()) {
            var deleted = financeOperationService.deleteOperation(parsed.operationId(), appUser.getId());
            if (deleted) {
                producerService.producerEdit(botViewFactory.operationCancelled(chatId, messageId));
            } else {
                producerService.producerEdit(botViewFactory.operationMessage(
                        chatId, messageId, "Не удалось удалить операцию (не найдена или чужая)."));
            }
            return;
        }

        if (parsed.isEdit()) {
            producerService.producerEdit(botViewFactory.operationMessage(
                    chatId, messageId,
                    "Редактирование пока в разработке. Удалите запись и введите операцию заново."));
            return;
        }

        if (parsed.isCategory()) {
            var category = ExpenseCategory.fromName(parsed.actionOrCategory());
            if (category == null) {
                return;
            }
            var updated = financeOperationService.updateCategory(
                    parsed.operationId(), appUser.getId(), category.name());
            if (!updated) {
                producerService.producerEdit(botViewFactory.operationMessage(
                        chatId, messageId, "Не удалось обновить категорию."));
                return;
            }
            var operation = financeOperationService.findByIdForUser(parsed.operationId(), appUser.getId())
                    .orElse(null);
            if (operation == null) {
                return;
            }
            var balance = financeOperationService.getBalance(appUser.getId());
            producerService.producerEdit(
                    botViewFactory.categorySelected(chatId, messageId, operation, category, balance));
        }
    }

    private SendMessage parseAndSave(AppUser appUser,
                                     Long chatId,
                                     OperationType type,
                                     String rawAmount,
                                     String description,
                                     String errorMsg) {
        var amountOpt = parseAmount(rawAmount);
        if (amountOpt.isEmpty()) {
            return botViewFactory.textMessage(chatId, errorMsg);
        }

        var amount = amountOpt.get().abs();
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return botViewFactory.textMessage(chatId, "Сумма операции должна быть больше 0.");
        }

        return saveAndBuildView(appUser, chatId, type, amount, description);
    }

    private SendMessage saveAndBuildView(AppUser appUser,
                                         Long chatId,
                                         OperationType type,
                                         BigDecimal amount,
                                         String description) {
        FinanceOperation operation = financeOperationService.createOperation(
                appUser.getId(), type, amount, null, description);
        if (operation == null) {
            return botViewFactory.textMessage(chatId, "Не удалось сохранить операцию. Попробуйте позже.");
        }
        var balance = financeOperationService.getBalance(appUser.getId());
        return botViewFactory.operationCreated(chatId, operation, balance);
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

    private Message asMessage(MaybeInaccessibleMessage maybeMessage) {
        if (maybeMessage instanceof Message message) {
            return message;
        }
        return null;
    }
}
