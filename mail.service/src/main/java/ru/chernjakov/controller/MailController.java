package ru.chernjakov.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.chernjakov.dto.MailParams;
import ru.chernjakov.service.MailSendService;

@RequestMapping("/mail")
@RestController
public class MailController {
    private final MailSendService mailSendService;

    public MailController(MailSendService mailSendService) {
        this.mailSendService = mailSendService;
    }

    @PostMapping("/send")
    public ResponseEntity<?> SendActivationMail(@RequestBody MailParams mailParams) {
        mailSendService.sendMail(mailParams);
        return ResponseEntity.ok().build();
    }
}
