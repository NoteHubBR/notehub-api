package br.com.notehub.application.chat.enums;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum HelpSection {

    GENTIA("gentia"),
    SHORTCUTS("shortcuts"),
    LANGUAGE("language"),
    SECURITY("security"),
    SESSIONS("sessions"),
    DELETE("delete"),
    HISTORY("history"),
    SEARCHES("searches"),
    SPONSORS("sponsors"),
    PRIVACY("privacy"),
    MUTUALS("mutuals"),
    NOTES("notes"),
    ENCRYPTED_NOTES("encryptedNotes"),
    HIDDEN_NOTES("hiddenNotes"),
    GHOST_NOTES("ghostNotes"),
    CLOSED_NOTES("closedNotes"),
    NOTIFICATIONS("notifications"),
    FEED("feed"),
    SUBSCRIPTIONS("subscriptions"),
    REPORT("report"),
    BLOCKED("blocked"),
    BAN("ban"),
    OTHER("other");

    private final String id;

    HelpSection(String id) {
        this.id = id;
    }

    public static boolean exists(String id) {
        return Arrays.stream(values()).anyMatch(s -> s.id.equals(id));
    }

    public static String ids() {
        return Arrays.stream(values()).map(s -> s.id).collect(Collectors.joining(", "));
    }

}