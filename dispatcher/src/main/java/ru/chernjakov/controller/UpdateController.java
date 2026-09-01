package ru.chernjakov.controller;

import lombok.extern.log4j.Log4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.chernjakov.service.UpdateProducer;
import ru.chernjakov.utils.MessageUtils;

import static ru.chernjakov.model.RabbitQueue.*;

@Component
@Log4j
public class UpdateController {
    private TelegramBot telegramBot;
    private final MessageUtils messageUtils;
    private final UpdateProducer updateProducer;

    public UpdateController(MessageUtils messageUtils, UpdateProducer updateProducer) {
        this.messageUtils = messageUtils;
        this.updateProducer = updateProducer;
    }

    public void registerBot(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    public void processUpdate(Update update) {
        if (update == null) {
            log.error("Received update is null");
            return;
        }

        if (update.hasCallbackQuery()) {
            processCallbackQuery(update);
            return;
        }

        if (update.hasMessage()) {
            distributeMessagesByType(update);
        } else {
            log.error("Unsupported message type is received");
        }
    }

    private void distributeMessagesByType(Update update) {
        var message = update.getMessage();
        if (message.hasText()) {
            processTextMessage(update);
        } else if (message.hasDocument()) {
            processDocsMessage(update);
        } else if (message.hasPhoto()) {
            processPhotoMessage(update);
        } else {
            setUnsupportedMessageTypeView(update);
        }
    }

    private void setUnsupportedMessageTypeView(Update update) {
        sendAnswer(messageUtils.generateSendMessageWithText(update, "Unsupported message type"));
    }

    private void setFileIsReceivedView(Update update) {
        sendAnswer(messageUtils.generateSendMessageWithText(update, "Файл получен! Обрабатывается..."));
    }

    /**
     * Отправляет уже собранный {@link SendMessage} в Telegram без изменения представления.
     * Клавиатуры и разметка собираются в node.
     */
    public void sendAnswer(SendMessage sendMessage) {
        telegramBot.sendAnswerMessage(sendMessage);
    }

    public void editAnswer(EditMessageText editMessageText) {
        telegramBot.editAnswerMessage(editMessageText);
    }

    private void processCallbackQuery(Update update) {
        var callbackQuery = update.getCallbackQuery();
        if (callbackQuery != null) {
            telegramBot.answerCallbackQuery(callbackQuery.getId());
        }
        updateProducer.produce(CALLBACK_MESSAGE_UPDATE, update);
    }

    private void processPhotoMessage(Update update) {
        updateProducer.produce(PHOTO_MESSAGE_UPDATE, update);
        setFileIsReceivedView(update);
    }

    private void processDocsMessage(Update update) {
        updateProducer.produce(DOC_MESSAGE_UPDATE, update);
        setFileIsReceivedView(update);
    }

    private void processTextMessage(Update update) {
        updateProducer.produce(TEXT_MESSAGE_UPDATE, update);
    }
}
