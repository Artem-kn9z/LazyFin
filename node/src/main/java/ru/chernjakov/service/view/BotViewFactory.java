package ru.chernjakov.service.view;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

@Component
public class BotViewFactory {
    private final ReplyKeyboardFactory replyKeyboardFactory;

    public BotViewFactory(ReplyKeyboardFactory replyKeyboardFactory) {
        this.replyKeyboardFactory = replyKeyboardFactory;
    }

    public SendMessage startMessage(Long chatId) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text("""
                        Добро пожаловать в LazyFin!
                        Я помогу навести порядок в финансах.

                        Выберите пункт меню ниже или введите /help.""")
                .replyMarkup(replyKeyboardFactory.mainMenu())
                .build();
    }

    public SendMessage textMessage(Long chatId, String text) {
        return SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
    }
}
