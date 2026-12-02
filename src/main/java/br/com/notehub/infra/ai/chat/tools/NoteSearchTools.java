package br.com.notehub.infra.ai.chat.tools;

import br.com.notehub.domain.note.NoteAccessPolicy;
import br.com.notehub.domain.note.NoteRepository;
import br.com.notehub.domain.user.User;
import br.com.notehub.domain.user.UserRepository;
import br.com.notehub.infra.ai.chat.tools.records.NoteSearchResult;
import br.com.notehub.infra.ai.vector.store.repository.VectorStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class NoteSearchTools {

    private final VectorStoreRepository storeRepository;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final NoteAccessPolicy accessPolicy;

    private static final int CANDIDATES = 15;
    private static final int MAX_RESULTS = 5;
    private static final double THRESHOLD = 0.5;
    public static final String USER_ID_KEY = "userId";


    private User requesting(ToolContext toolContext) {
        Object id = toolContext.getContext().get(USER_ID_KEY);
        if (id == null) return null;
        return userRepository.findById(UUID.fromString(id.toString())).orElse(null);
    }

    @Tool(description = "Searches public notes by meaning. Use it whenever the user is looking for notes about a topic.")
    public NoteSearchResult searchNotes(
            @ToolParam(description = "The topic to search for, as a short phrase") String query,
            ToolContext toolContext
    ) {
        User requesting = requesting(toolContext);
        List<NoteSearchResult.NoteHit> hits = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (Document chunk : storeRepository.search(query, CANDIDATES, THRESHOLD)) {
            Object raw = chunk.getMetadata().get("noteId");
            if (raw == null) continue;
            UUID noteId = UUID.fromString(raw.toString());
            if (!seen.add(noteId)) continue;
            noteRepository.findNote(noteId)
                    .filter(note -> !note.isEncrypted())
                    .filter(note -> accessPolicy.canRead(requesting, note))
                    .map(note -> NoteSearchResult.NoteHit.from(note, chunk))
                    .ifPresent(hits::add);
            if (hits.size() == MAX_RESULTS) break;
        }
        return new NoteSearchResult(hits);
    }

}