package ru.chernjakov.service;

import org.json.JSONException;
import org.telegram.telegrambots.meta.api.objects.Message;
import ru.chernjakov.entity.AppDocument;

public interface FileService {
    AppDocument processDoc(Message externalMessage) throws JSONException;
}
