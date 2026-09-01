package ru.chernjakov.service;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import ru.chernjakov.entity.AppUser;

public interface AppUserService {
    AppUser findOrSaveAppUser(Update update);

    AppUser findOrSaveAppUser(User telegramUser);

    String registerUser(AppUser appUser);

    String setEmail(AppUser appUser, String email);

    String cancelProcess(AppUser appUser);

    /**
     * @return текст ошибки или {@code null}, если пользователь может загружать контент
     */
    String checkContentAccess(AppUser appUser);
}
