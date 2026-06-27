package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.json.JSONException;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.entity.AppUser;
import ru.chernjakov.entity.RawData;
import ru.chernjakov.entity.enums.OperationType;
import ru.chernjakov.exceptions.UploadFileException;
import ru.chernjakov.repository.AppUserRepository;
import ru.chernjakov.repository.RawDataRepository;
import ru.chernjakov.service.AppUserService;
import ru.chernjakov.service.FileService;
import ru.chernjakov.service.FinanceOperationService;
import ru.chernjakov.service.MainService;
import ru.chernjakov.service.ProducerService;
import ru.chernjakov.service.enums.LinkType;
import ru.chernjakov.service.enums.ServiceCommand;

import java.math.BigDecimal;

import static ru.chernjakov.entity.enums.UserState.BASIC_STATE;
import static ru.chernjakov.entity.enums.UserState.WAIT_FOR_EMAIL_STATE;
import static ru.chernjakov.service.enums.ServiceCommand.*;

@Log4j
@Service
public class MainServiceImpl implements MainService {
    private final RawDataRepository rawDataRepository;
    private final AppUserRepository appUserRepository;
    private final ProducerService producerService;
    private final AppUserService appUserService;
    private final FileService fileService;
    private final FinanceOperationService financeOperationService;

    public MainServiceImpl(RawDataRepository rawDataRepository,
                           AppUserRepository appUserRepository,
                           ProducerService producerService,
                           AppUserService appUserService,
                           FileService fileService,
                           FinanceOperationService financeOperationService) {
        this.rawDataRepository = rawDataRepository;
        this.appUserRepository = appUserRepository;
        this.producerService = producerService;
        this.appUserService = appUserService;
        this.fileService = fileService;
        this.financeOperationService = financeOperationService;
    }

    @Override
    public void processTextMessage(Update update) {
        saveRowData(update);
        var appUser = findOrSaveAppUser(update);
        var userState =appUser.getState();
        var text = update.getMessage().getText();
        var output = "";

        var serviceCommand = ServiceCommand.fromValue(text);

        log.debug(serviceCommand);
        if (CANCEL.equals(serviceCommand)) {
            output = cancelProcess(appUser);
        } else if (BASIC_STATE.equals(userState)) {
            output = processServiceCommand(appUser,text);
            log.debug("You're cool man!");
        } else if (WAIT_FOR_EMAIL_STATE.equals(userState)) {
            output = appUserService.setEmail(appUser, text);
        } else {
            log.error("Unknown user state: " + userState);
            output = "Неизвестная ошибка! Введите /cancel и попробуйте снова!";
        }

        var chatId = update.getMessage().getChatId();
        sendAnswer(output, chatId);
    }

    @Override
    public void processDocMessage(Update update) {

        if (!update.getMessage().hasDocument()) {
            log.warn("Получено сообщение без документа");
            sendAnswer("Пожалуйста, отправьте файл в виде документа.", update.getMessage().getChatId());
            return;
        }
        log.debug(update.getMessage().toString());
        saveRowData(update);
        var appUser = findOrSaveAppUser(update);
        var chatId = update.getMessage().getChatId();

        if(isNotAllowToSendContent(chatId,appUser)){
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
//            throw new RuntimeException(e);
        }
    }

    private boolean isNotAllowToSendContent(Long chatId, AppUser appUser) {
        var userState = appUser.getState();
        if(!appUser.getIsActive()){
            var error = "Зарегистрируйтесь или активируйте свою учетную запись для загрузки контента.";
            sendAnswer(error, chatId);
            return true;
        } else if (!BASIC_STATE.equals(userState)) {
            var error = "Отмените текущую команду с помощью /cancel для отправки файлов.";
            sendAnswer(error, chatId);
            return true;
        }
        return false;
    }

    @Override
    public void processPhotoMessage(Update update) {
        saveRowData(update);
        var appUser = findOrSaveAppUser(update);
        var chatId = update.getMessage().getChatId();
        if(isNotAllowToSendContent(chatId,appUser)){
            return;
        }

        try {
            AppPhoto photo = fileService.processPhoto(update.getMessage());
            String link = fileService.generateLink(photo.getId(), LinkType.GET_PHOTO);
            var answer = "Фото успешно загружено! Ссылка для скачивания: " + link;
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

    private void sendAnswer(String output, Long chatId) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId.toString())
                .text(output)
                .build();
        producerService.producerAnswer(sendMessage);
    }

    private String processServiceCommand(AppUser appUser, String cmd) {
        var financeReply = tryProcessFinanceShortcuts(appUser, cmd);
        if (financeReply != null) {
            return financeReply;
        }

        var serviceCommand = ServiceCommand.fromValue(cmd);
        if(REGISTRATION.equals(serviceCommand)) {
            return appUserService.registerUser(appUser);
        } else if(HELP.equals(serviceCommand)) {
            return help();
        } else if (START.equals(serviceCommand)) {
            return "Приветствую! Чтобы посмотреть список доступных команд введите /help";
        } else {
            return "Неизвестная команда! Чтобы посмотреть список доступных команд введите /help";
        }
    }

    /**
     * Same business rules as REST ({@code FinanceOperationService} from common-jpa).
     * Keyboard labels match dispatcher {@code UpdateController} (Доход / Расход / Баланс).
     */
    private String tryProcessFinanceShortcuts(AppUser appUser, String text) {
        if (text == null) {
            return null;
        }
        var trimmed = text.trim();
        if ("Баланс".equals(trimmed)) {
            var balance = financeOperationService.getBalance(appUser.getId());
            return "Баланс: " + balance.toPlainString();
        }
        var parts = trimmed.split("\\s+", 3);
        if (parts.length >= 2 && "Доход".equals(parts[0])) {
            try {
                var amount = new BigDecimal(parts[1].replace(',', '.'));
                var description = parts.length > 2 ? parts[2] : null;
                if (financeOperationService.createOperation(
                        appUser.getId(), OperationType.INCOME, amount, null, description) == null) {
                    return "Не удалось сохранить операцию.";
                }
                return "Доход записан: " + amount.toPlainString();
            } catch (NumberFormatException e) {
                return "Не удалось разобрать сумму. Пример: Доход 250.50";
            }
        }
        if (parts.length >= 2 && "Расход".equals(parts[0])) {
            try {
                var amount = new BigDecimal(parts[1].replace(',', '.'));
                var description = parts.length > 2 ? parts[2] : null;
                if (financeOperationService.createOperation(
                        appUser.getId(), OperationType.EXPENSE, amount, null, description) == null) {
                    return "Не удалось сохранить операцию.";
                }
                return "Расход записан: " + amount.toPlainString();
            } catch (NumberFormatException e) {
                return "Не удалось разобрать сумму. Пример: Расход 99.90 кофе";
            }
        }
        if ("Доход".equals(trimmed) || "Расход".equals(trimmed)) {
            return "Укажите сумму в одном сообщении, например: «Доход 150» или «Расход 100 продукты».";
        }
        return null;
    }

    private String help() {
        return """
                Список доступных комманд:
                /cancel - отмена выполнения текущей команды;
                /registration - регистрация пользователя;
                Финансы: «Баланс», «Доход 100», «Расход 50 описание»;
                """;
    }

    private String cancelProcess(AppUser appUser) {
        appUser.setState(BASIC_STATE);
        appUserRepository.save(appUser);
        return "Команда отменена!";
    }

    private AppUser findOrSaveAppUser(Update update){
        User telegramUser = update.getMessage().getFrom();
        var optional = appUserRepository.findByTelegramUserId(telegramUser.getId());
        if(optional.isEmpty()){
            AppUser transientAppUser = AppUser.builder()
                    .telegramUserId(telegramUser.getId())
                    .username(telegramUser.getUserName())
                    .firstName(telegramUser.getFirstName())
                    .lastName(telegramUser.getLastName())
                    .isActive(false)
                    .state(BASIC_STATE)
                    .build();

            return appUserRepository.save(transientAppUser);
        }
        return optional.get();
    }

    private void saveRowData(Update update) {
        RawData rawData = RawData.builder()
                .event(update)
                .build();
        rawDataRepository.save(rawData);
    }
}
