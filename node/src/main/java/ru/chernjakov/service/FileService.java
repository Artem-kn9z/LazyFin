package ru.chernjakov.service;

import org.json.JSONException;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;

public interface FileService {
    AppDocument processDoc(Message telegramMessage) throws JSONException;
    AppPhoto processPhoto(Message telegramMessage) throws JSONException;
}
