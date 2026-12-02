package br.com.notehub.application.chat.records;

import java.util.List;

public record ChatAnswer(String message, List<ChatLink> links) {
}