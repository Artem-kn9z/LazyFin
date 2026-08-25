package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.json.JSONException;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.exceptions.UploadFileException;
import ru.chernjakov.service.DocumentService;
import ru.chernjakov.service.MainService;
import ru.chernjakov.service.enums.LinkType;

@Log4j
public class DocumentServiceImpl implements DocumentService {
    private final MainService mainService;

    public DocumentServiceImpl(MainService mainService) {
        this.mainService = mainService;
    }

    @Override
    public void processDocMessage(Update update) {

        if (!update.getMessage().hasDocument()) {
            log.warn("Получено сообщение без документа");
            mainService.sendAnswer("Пожалуйста, отправьте файл в виде документа.", update.getMessage().getChatId());
            return;
        }
        log.debug(update.getMessage().toString());
        saveRowData(update);
        var appUser = findOrSaveAppUser(update);
        var chatId = update.getMessage().getChatId();

        if (isNotAllowToSendContent(chatId, appUser)) {
            return;
        }

        try {
            AppDocument doc = fileService.processDoc(update.getMessage());
            String link = fileService.generateLink(doc.getId(), LinkType.GET_DOC);
            var answer = "Документ успешно загружен! "
                    + "Ссылка для скачивания: " + link;
            sendAnswer(answer, chatId);
        } catch (UploadFileException ex) {
            log.error(ex);
            String error = "К сожалению, загрузка файла не удалась. Повторите попытку позже.";
            sendAnswer(error, chatId);
        } catch (JSONException e) {
            log.error("Ошибка при обработке JSON", e);
            String error = "Произошла ошибка при обработке документа. Попробуйте позже.";
            sendAnswer(error, chatId);
        }
    }
}
