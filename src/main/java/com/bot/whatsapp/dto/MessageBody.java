package com.bot.whatsapp.dto;

public record MessageBody(String number, Options options, TextMessage textMessage) {
}
