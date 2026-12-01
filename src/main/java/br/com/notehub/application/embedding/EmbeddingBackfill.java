package br.com.notehub.application.embedding;

import br.com.notehub.domain.note.NoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "embedding.backfill.enabled", havingValue = "true")
public class EmbeddingBackfill {

    private final NoteRepository repository;
    private final EmbeddingService embeddingService;

    @EventListener(ApplicationReadyEvent.class)
    public void run() throws InterruptedException {
        Pageable pageable = PageRequest.of(0, 50, Sort.by("id"));
        Page<UUID> ids;
        do {
            ids = repository.findIndexableIds(pageable);
            for (UUID id : ids) {
                embeddingService.sync(id);
                Thread.sleep(700);   // folga para o rate limit do free tier
            }
            log.info("Backfill: página {} concluída", pageable.getPageNumber());
            pageable = ids.nextPageable();
        } while (ids.hasNext());
        log.info("Backfill concluído");
    }

}
