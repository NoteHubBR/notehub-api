package br.com.notehub.infra.ai.document.mapper;

import br.com.notehub.domain.note.Note;
import br.com.notehub.domain.tag.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class NoteDocumentMapper {

    private final TokenTextSplitter splitter;

    private Document toChunk(Note note, String header, Document part, int index) {
        Map<String, Object> metadata = new HashMap<>(part.getMetadata());
        metadata.put("chunk", index);
        return Document.builder()
                .id(chunkId(note.getId(), index))
                .text(header + part.getText())
                .metadata(metadata)
                .build();
    }

    private String chunkId(UUID noteId, int index) {
        return UUID.nameUUIDFromBytes((noteId + ":" + index).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String header(Note note) {
        return """
                Título: %s
                Descrição: %s
                Tags: %s
                
                """.formatted(note.getName(), orEmpty(note.getDescription()), tags(note));
    }

    private Map<String, Object> baseMetadata(Note note) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("noteId", note.getId().toString());
        metadata.put("name", note.getName());
        metadata.put("fullName", note.getFullName());
        metadata.put("description", orEmpty(note.getDescription()));
        metadata.put("tags", tags(note));
        if (note.getUser() != null) metadata.put("author", note.getUser().getUsername());
        return metadata;
    }

    private String tags(Note note) {
        return note.getTags().stream().map(Tag::getName).collect(Collectors.joining(", "));
    }

    private String orEmpty(String value) {
        return value == null ? "" : value;
    }

    public boolean isIndexable(Note note) {
        return !note.isEncrypted()
                && !note.isHidden()
                && note.getMarkdown() != null
                && !note.getMarkdown().isBlank();
    }

    public List<Document> toChunks(Note note) {
        if (!isIndexable(note)) return List.of();
        Document source = Document.builder()
                .text(note.getMarkdown())
                .metadata(baseMetadata(note))
                .build();
        List<Document> parts = splitter.apply(List.of(source));
        String header = header(note);
        return IntStream.range(0, parts.size())
                .mapToObj(i -> toChunk(note, header, parts.get(i), i))
                .toList();
    }

}