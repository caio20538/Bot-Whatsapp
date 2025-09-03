package com.bot.whatsapp.exeptions;

public class NumberNotRegisteredException extends RuntimeException {
    private final String number;

    public NumberNotRegisteredException(String number) {
        super("Número não registrado: " + number);
        this.number = number;
    }

    public String getNumber() {
        return number;
    }
}
