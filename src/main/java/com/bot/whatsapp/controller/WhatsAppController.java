package com.bot.whatsapp.controller;

import com.bot.whatsapp.dto.request.MessageRequest;
import com.bot.whatsapp.service.WhatsAppService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WhatsAppController {

    private final WhatsAppService service;

    public WhatsAppController(WhatsAppService service) {
        this.service = service;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestBody MessageRequest request) {
        return service.sendTextMessage(request.numbers(), request.text());
    }
}
