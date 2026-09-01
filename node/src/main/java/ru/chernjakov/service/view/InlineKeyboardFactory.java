package ru.chernjakov.service.view;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import ru.chernjakov.entity.enums.ExpenseCategory;

import java.util.ArrayList;
import java.util.List;

@Component
public class InlineKeyboardFactory {

    public InlineKeyboardMarkup expenseCategories(Long operationId) {
        List<InlineKeyboardRow> rows = new ArrayList<>();

        InlineKeyboardRow row1 = new InlineKeyboardRow();
        row1.add(button(ExpenseCategory.FOOD.getButtonLabel(),
                CallbackData.category(ExpenseCategory.FOOD.name(), operationId)));
        row1.add(button(ExpenseCategory.TRANSPORT.getButtonLabel(),
                CallbackData.category(ExpenseCategory.TRANSPORT.name(), operationId)));
        rows.add(row1);

        InlineKeyboardRow row2 = new InlineKeyboardRow();
        row2.add(button(ExpenseCategory.HOME.getButtonLabel(),
                CallbackData.category(ExpenseCategory.HOME.name(), operationId)));
        row2.add(button(ExpenseCategory.OTHER.getButtonLabel(),
                CallbackData.category(ExpenseCategory.OTHER.name(), operationId)));
        rows.add(row2);

        rows.add(actionRow(operationId));
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    public InlineKeyboardMarkup operationActions(Long operationId) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        rows.add(actionRow(operationId));
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    private InlineKeyboardRow actionRow(Long operationId) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(button("✏️ Изменить", CallbackData.edit(operationId)));
        row.add(button("❌ Удалить запись", CallbackData.delete(operationId)));
        return row;
    }

    private InlineKeyboardButton button(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton(text);
        button.setCallbackData(callbackData);
        return button;
    }
}
