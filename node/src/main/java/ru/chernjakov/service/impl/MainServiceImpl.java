package ru.chernjakov.service.impl;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.chernjakov.entity.RawData;
import ru.chernjakov.repository.RawDataRepository;
import ru.chernjakov.service.MainService;
import ru.chernjakov.service.ProducerService;

@Service
public class MainServiceImpl implements MainService {
    private final ProducerService producerService;
    private final RawDataRepository rawDataRepository;

    public MainServiceImpl(ProducerService producerService, RawDataRepository rawDataRepository) {
        this.producerService = producerService;
        this.rawDataRepository = rawDataRepository;
    }

    @Override
    public void processTextMessage(Update update) {
        saveRowData(update);

        var message = update.getMessage();
        var sendMessage = new SendMessage();
        sendMessage.setChatId(message.getChatId().toString());
        sendMessage.setText("Hello from node!");
        producerService.producerAnswer(sendMessage);
    }

    private void saveRowData(Update update) {
        RawData rawData = RawData.builder()
                .event(update)
                .build();
        rawDataRepository.save(rawData);
    }
}
