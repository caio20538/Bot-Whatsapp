package com.bot.whatsapp.dto.request;

import java.util.List;

public record MessageRequest(List<String> numbers, String text) {
}
