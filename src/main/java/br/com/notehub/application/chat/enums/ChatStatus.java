package br.com.notehub.application.chat.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum ChatStatus {
    ONLINE, BUSY;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

}