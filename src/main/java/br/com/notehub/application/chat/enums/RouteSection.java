package br.com.notehub.application.chat.enums;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum RouteSection {

    HOME("/"),
    DASHBOARD("/dashboard"),
    SPONSORSHIP("/sponsorship"),
    SEARCH("/search"),
    NEW("/new"),
    SETTINGS("/settings"),
    SETTINGS_ACCOUNT("/settings/account"),
    SETTINGS_SUBSCRIPTIONS("/settings/account/subscriptions"),
    SETTINGS_INFO("/settings/account/info"),
    SETTINGS_VISIBILITY("/settings/account/visibility"),
    SETTINGS_EMAIL("/settings/account/email"),
    SETTINGS_PASSWORD("/settings/account/password"),
    SETTINGS_SESSIONS("/settings/account/sessions"),
    SETTINGS_DELETE("/settings/account/delete"),
    SETTINGS_APPEARANCE("/settings/appearance"),
    SETTINGS_SPONSORSHIP("/settings/sponsorship"),
    HELP("/help"),
    CHANGELOG("/changelog"),
    TERMS("/terms"),
    POLICY("/policy"),
    COOKIES("/cookies");

    private final String path;

    RouteSection(String path) {
        this.path = path;
    }

    public static boolean exists(String path) {
        return Arrays.stream(values()).anyMatch(r -> r.path.equals(path));
    }

    public static String paths() {
        return Arrays.stream(values()).map(r -> r.path).collect(Collectors.joining(", "));
    }

}