package ru.chernjakov.service.impl;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import ru.chernjakov.controller.UpdateController;
import ru.chernjakov.service.AnswerConsumer;

import static ru.chernjakov.model.RabbitQueue.ANSWER_MESSAGE;
import static ru.chernjakov.model.RabbitQueue.EDIT_MESSAGE;

@Service
public class AnswerConsumerImpl implements AnswerConsumer {
    private final UpdateController updateController;

    public AnswerConsumerImpl(UpdateController updateController) {
        this.updateController = updateController;
    }

    @Override
    @RabbitListener(queues = ANSWER_MESSAGE)
    public void consume(SendMessage sendMessage) {
        updateController.sendAnswer(sendMessage);
    }

    @Override
    @RabbitListener(queues = EDIT_MESSAGE)
    public void consumeEdit(EditMessageText editMessageText) {
        updateController.editAnswer(editMessageText);
    }
}
