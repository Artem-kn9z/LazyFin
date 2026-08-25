package ru.chernjakov.service;

import org.json.JSONException;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.service.enums.LinkType;

public interface FileService {
    AppDocument processDoc(Message telegramMessage) throws JSONException;
    AppPhoto processPhoto(Message telegramMessage) throws JSONException;
    String generateLink(Long docId, LinkType linkType);
}
