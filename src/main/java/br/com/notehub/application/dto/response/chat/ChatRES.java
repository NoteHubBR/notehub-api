package br.com.notehub.application.dto.response.chat;

import br.com.notehub.application.chat.records.ChatLink;

import java.util.List;

public record ChatRES(
        String message,
        List<ChatLink> links
) {
}