package ru.chernjakov.service.view;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import ru.chernjakov.entity.FinanceOperation;
import ru.chernjakov.entity.enums.ExpenseCategory;
import ru.chernjakov.entity.enums.OperationType;

import java.math.BigDecimal;
import java.util.Collections;

@Component
public class BotViewFactory {
    private final ReplyKeyboardFactory replyKeyboardFactory;
    private final InlineKeyboardFactory inlineKeyboardFactory;

    public BotViewFactory(ReplyKeyboardFactory replyKeyboardFactory,
                          InlineKeyboardFactory inlineKeyboardFactory) {
        this.replyKeyboardFactory = replyKeyboardFactory;
        this.inlineKeyboardFactory = inlineKeyboardFactory;
    }

    public SendMessage startMessage(Long chatId) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text("""
                        Добро пожаловать в LazyFin!
                        Я помогу навести порядок в финансах.

                        Выберите пункт меню ниже или введите /help.""")
                .replyMarkup(replyKeyboardFactory.mainMenu())
                .build();
    }

    public SendMessage textMessage(Long chatId, String text) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
    }

    public SendMessage operationCreated(Long chatId, FinanceOperation operation, BigDecimal balance) {
        var text = formatOperationCreated(operation, balance);
        var builder = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text);

        if (operation.getType() == OperationType.EXPENSE) {
            builder.replyMarkup(inlineKeyboardFactory.expenseCategories(operation.getId()));
        } else {
            builder.replyMarkup(inlineKeyboardFactory.operationActions(operation.getId()));
        }
        return builder.build();
    }

    public EditMessageText operationCancelled(Long chatId, Integer messageId) {
        return EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text("Операция отменена")
                .replyMarkup(InlineKeyboardMarkup.builder().keyboard(Collections.emptyList()).build())
                .build();
    }

    public EditMessageText categorySelected(Long chatId,
                                            Integer messageId,
                                            FinanceOperation operation,
                                            ExpenseCategory category,
                                            BigDecimal balance) {
        return EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(formatOperationCreated(operation, balance)
                        + "\nКатегория: " + category.getButtonLabel())
                .replyMarkup(inlineKeyboardFactory.operationActions(operation.getId()))
                .build();
    }

    public EditMessageText operationMessage(Long chatId, Integer messageId, String text) {
        return EditMessageText.builder()
                .chatId(chatId.toString())
                .messageId(messageId)
                .text(text)
                .build();
    }

    private String formatOperationCreated(FinanceOperation operation, BigDecimal balance) {
        var prefix = operation.getType() == OperationType.INCOME
                ? "🟢 Записан доход: "
                : "🔴 Записан расход: ";
        var description = operation.getDescription() == null || operation.getDescription().isBlank()
                ? ""
                : " (" + operation.getDescription() + ")";
        var categoryHint = operation.getType() == OperationType.EXPENSE && operation.getCategory() == null
                ? "\nВыберите категорию для отчета:"
                : "";
        return prefix + operation.getAmount().toPlainString() + " ₽" + description
                + categoryHint
                + "\nБаланс: " + balance.toPlainString() + " ₽";
    }
}
