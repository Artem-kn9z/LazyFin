package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.json.JSONException;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.entity.AppUser;
import ru.chernjakov.entity.RawData;
import ru.chernjakov.exceptions.UploadFileException;
import ru.chernjakov.repository.RawDataRepository;
import ru.chernjakov.service.AppUserService;
import ru.chernjakov.service.FileService;
import ru.chernjakov.service.FinanceService;
import ru.chernjakov.service.MainService;
import ru.chernjakov.service.ProducerService;
import ru.chernjakov.service.enums.LinkType;
import ru.chernjakov.service.enums.ServiceCommand;
import ru.chernjakov.service.view.BotViewFactory;
import ru.chernjakov.service.view.MainMenuButtons;

import static ru.chernjakov.entity.enums.UserState.BASIC_STATE;
import static ru.chernjakov.entity.enums.UserState.WAIT_FOR_EMAIL_STATE;
import static ru.chernjakov.service.enums.ServiceCommand.*;

@Log4j
@Service
public class MainServiceImpl implements MainService {
    private final RawDataRepository rawDataRepository;
    private final ProducerService producerService;
    private final AppUserService appUserService;
    private final FileService fileService;
    private final FinanceService financeService;
    private final BotViewFactory botViewFactory;

    public MainServiceImpl(RawDataRepository rawDataRepository,
                           ProducerService producerService,
                           AppUserService appUserService,
                           FileService fileService,
                           FinanceService financeService,
                           BotViewFactory botViewFactory) {
        this.rawDataRepository = rawDataRepository;
        this.producerService = producerService;
        this.appUserService = appUserService;
        this.fileService = fileService;
        this.financeService = financeService;
        this.botViewFactory = botViewFactory;
    }

    @Override
    public void processTextMessage(Update update) {
        saveRawData(update);
        var appUser = appUserService.findOrSaveAppUser(update);
        var userState = appUser.getState();
        var text = update.getMessage().getText();
        var chatId = update.getMessage().getChatId();

        var serviceCommand = ServiceCommand.fromValue(text);
        log.debug(serviceCommand);

        if (CANCEL.equals(serviceCommand)) {
            sendAnswer(appUserService.cancelProcess(appUser), chatId);
            return;
        }

        if (START.equals(serviceCommand)) {
            producerService.producerAnswer(botViewFactory.startMessage(chatId));
            return;
        }

        if (BASIC_STATE.equals(userState)) {
            processBasicState(appUser, chatId, text);
        } else if (WAIT_FOR_EMAIL_STATE.equals(userState)) {
            sendAnswer(appUserService.setEmail(appUser, text), chatId);
        } else {
            log.error("Unknown user state: " + userState);
            sendAnswer("Неизвестная ошибка! Введите /cancel и попробуйте снова!", chatId);
        }
    }

    @Override
    public void processCallbackQuery(Update update) {
        saveRawData(update);
        var callbackQuery = update.getCallbackQuery();
        if (callbackQuery == null || callbackQuery.getFrom() == null) {
            log.warn("Callback without user");
            return;
        }
        var appUser = appUserService.findOrSaveAppUser(callbackQuery.getFrom());
        financeService.handleCallback(appUser, callbackQuery);
    }

    @Override
    public void processDocMessage(Update update) {
        if (!update.getMessage().hasDocument()) {
            log.warn("Получено сообщение без документа");
            sendAnswer("Пожалуйста, отправьте файл в виде документа.", update.getMessage().getChatId());
            return;
        }

        saveRawData(update);
        var appUser = appUserService.findOrSaveAppUser(update);
        var chatId = update.getMessage().getChatId();

        if (denyContentIfNeeded(chatId, appUser)) {
            return;
        }

        try {
            AppDocument doc = fileService.processDoc(update.getMessage());
            String link = fileService.generateLink(doc.getId(), LinkType.GET_DOC);
            sendAnswer("Документ успешно загружен! Ссылка для скачивания: " + link, chatId);
        } catch (UploadFileException ex) {
            log.error(ex);
            sendAnswer("К сожалению, загрузка файла не удалась. Повторите попытку позже.", chatId);
        } catch (JSONException e) {
            log.error("Ошибка при обработке JSON", e);
            sendAnswer("Произошла ошибка при обработке документа. Попробуйте позже.", chatId);
        }
    }

    @Override
    public void processPhotoMessage(Update update) {
        saveRawData(update);
        var appUser = appUserService.findOrSaveAppUser(update);
        var chatId = update.getMessage().getChatId();

        if (denyContentIfNeeded(chatId, appUser)) {
            return;
        }

        try {
            AppPhoto photo = fileService.processPhoto(update.getMessage());
            String link = fileService.generateLink(photo.getId(), LinkType.GET_PHOTO);
            sendAnswer("Фото успешно загружено! Ссылка для скачивания: " + link, chatId);
        } catch (UploadFileException ex) {
            log.error(ex);
            sendAnswer("К сожалению, загрузка файла не удалась. Повторите попытку позже.", chatId);
        } catch (JSONException e) {
            log.error("Ошибка при обработке JSON", e);
            sendAnswer("Произошла ошибка при обработке документа. Попробуйте позже.", chatId);
        }
    }

    private void processBasicState(AppUser appUser, Long chatId, String text) {
        var menuReply = handleMainMenuButton(appUser, chatId, text);
        if (menuReply != null) {
            producerService.producerAnswer(menuReply);
            return;
        }

        var financeReply = financeService.handleText(appUser, chatId, text);
        if (financeReply != null) {
            producerService.producerAnswer(financeReply);
            return;
        }

        var serviceCommand = ServiceCommand.fromValue(text);
        if (REGISTRATION.equals(serviceCommand)) {
            sendAnswer(appUserService.registerUser(appUser), chatId);
            return;
        }
        if (HELP.equals(serviceCommand)) {
            sendAnswer(help(), chatId);
            return;
        }
        sendAnswer("Неизвестная команда! Чтобы посмотреть список доступных команд введите /help", chatId);
    }

    private SendMessage handleMainMenuButton(AppUser appUser, Long chatId, String text) {
        if (MainMenuButtons.BALANCE_AND_REPORT.equals(text)) {
            return financeService.handleText(appUser, chatId, "Баланс");
        }
        if (MainMenuButtons.QUICK_OPERATION.equals(text)) {
            return botViewFactory.textMessage(chatId,
                    "Быстрая операция: напишите, например, «Доход 1500» или «Расход 300 молоко».");
        }
        if (MainMenuButtons.CATEGORIES.equals(text)) {
            return botViewFactory.textMessage(chatId, "Раздел «Категории» пока в разработке.");
        }
        if (MainMenuButtons.SETTINGS.equals(text)) {
            return botViewFactory.textMessage(chatId,
                    "Раздел «Настройки» пока в разработке. Доступно: /registration, /help, /cancel.");
        }
        return null;
    }

    private boolean denyContentIfNeeded(Long chatId, AppUser appUser) {
        var error = appUserService.checkContentAccess(appUser);
        if (error != null) {
            sendAnswer(error, chatId);
            return true;
        }
        return false;
    }

    private void sendAnswer(String output, Long chatId) {
        producerService.producerAnswer(botViewFactory.textMessage(chatId, output));
    }

    private String help() {
        return """
                Список доступных комманд:
                /start - главное меню;
                /cancel - отмена выполнения текущей команды;
                /registration - регистрация пользователя;
                Финансы: «Баланс», «Доход 100», «Расход 50 описание»;
                """;
    }

    private void saveRawData(Update update) {
        rawDataRepository.save(RawData.builder()
                .event(update)
                .build());
    }
}
