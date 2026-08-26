package ru.chernjakov.service;

import ru.chernjakov.entity.AppUser;

public interface FinanceService {

    /**
     * Обрабатывает финансовое текстовое сообщение.
     *
     * @return текст ответа боту или {@code null}, если сообщение не про финансы
     */
    String handleText(AppUser appUser, String text);
}
