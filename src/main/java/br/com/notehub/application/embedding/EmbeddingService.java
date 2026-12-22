package br.com.notehub.application.embedding;

import br.com.notehub.domain.note.NoteRepository;
import br.com.notehub.infra.ai.document.mapper.NoteDocumentMapper;
import br.com.notehub.infra.ai.vector.store.repository.VectorStoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final NoteRepository repository;
    private final VectorStoreRepository storeRepository;
    private final NoteDocumentMapper mapper;

    public void sync(UUID noteId) {
        List<Document> chunks = repository.findNote(noteId)
                .map(mapper::toChunks)
                .orElse(List.of());
        if (chunks.isEmpty()) {
            storeRepository.deleteByNoteId(noteId);
            log.debug("Nota {} removida do índice", noteId);
            return;
        }
        storeRepository.saveAll(chunks);
        storeRepository.deleteStaleChunks(noteId, chunks.size());
        log.debug("Nota {} indexada com {} chunks", noteId, chunks.size());
    }

}