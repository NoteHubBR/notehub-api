package br.com.notehub.application.events.note;

import br.com.notehub.application.embedding.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoteEventListener {

    private final EmbeddingService embeddingService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(NoteChangedEvent event) {
        try {
            embeddingService.sync(event.noteId());
        } catch (Exception e) {
            log.error("Falha ao sincronizar embedding da nota {}", event.noteId(), e);
        }
    }

}