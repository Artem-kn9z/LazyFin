package ru.chernjakov.service;

import ru.chernjakov.dto.MailParams;

public interface MailSendService {
    void sendMail(MailParams mailParams);
}
