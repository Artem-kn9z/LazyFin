package ru.chernjakov.service;

import org.telegram.telegrambots.meta.api.objects.Update;

public interface PhotoService {
    void processPhotoMessage(Update update);
}
