package ru.chernjakov.service;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import ru.chernjakov.entity.AppUser;

public interface FinanceService {

    /**
     * @return готовый ответ или {@code null}, если сообщение не про финансы
     */
    SendMessage handleText(AppUser appUser, Long chatId, String text);

    void handleCallback(AppUser appUser, CallbackQuery callbackQuery);
}
