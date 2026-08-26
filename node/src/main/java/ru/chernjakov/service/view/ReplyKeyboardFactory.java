package ru.chernjakov.service.view;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.List;

@Component
public class ReplyKeyboardFactory {

    public ReplyKeyboardMarkup mainMenu() {
        KeyboardRow row1 = new KeyboardRow(
                MainMenuButtons.BALANCE_AND_REPORT,
                MainMenuButtons.QUICK_OPERATION
        );
        KeyboardRow row2 = new KeyboardRow(
                MainMenuButtons.CATEGORIES,
                MainMenuButtons.SETTINGS
        );

        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(row1, row2))
                .resizeKeyboard(true)
                .isPersistent(true)
                .build();
    }
}
