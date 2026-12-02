package br.com.notehub.application.chat.records;

import br.com.notehub.application.chat.enums.ChatLinkType;

public record ChatLink(ChatLinkType type, String target) {
}