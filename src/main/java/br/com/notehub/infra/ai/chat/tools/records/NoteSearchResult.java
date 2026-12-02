package br.com.notehub.infra.ai.chat.tools.records;

import br.com.notehub.domain.note.Note;
import br.com.notehub.domain.tag.Tag;
import jakarta.annotation.Nullable;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.stream.Collectors;

public record NoteSearchResult(List<NoteHit> notes) {

    public record NoteHit(
            String fullName,
            String name,
            String description,
            String tags, @Nullable
            String author,
            String excerpt
    ) {
        public static NoteHit from(Note note, Document chunk) {
            String tags = note.getTags().stream().map(Tag::getName).collect(Collectors.joining(", "));
            String text = chunk.getText() == null ? "" : chunk.getText();
            return new NoteHit(
                    note.getFullName(),
                    note.getName(),
                    note.getDescription() == null ? "" : note.getDescription(),
                    tags,
                    note.getUser() == null ? null : note.getUser().getUsername(),
                    text.length() > 400 ? text.substring(0, 400) : text);
        }
    }

}