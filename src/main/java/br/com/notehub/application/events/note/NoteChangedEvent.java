package br.com.notehub.application.events.note;

import java.util.UUID;

public record NoteChangedEvent(UUID noteId) {
}