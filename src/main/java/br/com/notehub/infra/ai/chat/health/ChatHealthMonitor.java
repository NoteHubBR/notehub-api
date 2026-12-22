package br.com.notehub.infra.ai.chat.health;

import br.com.notehub.infra.exception.CustomExceptions;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ChatHealthMonitor {

    private static final Duration COOLDOWN = Duration.ofSeconds(60);

    private final AtomicReference<Instant> busyUntil = new AtomicReference<>();

    public void recordSuccess() {
        busyUntil.set(null);
    }

    public void recordFailure(RuntimeException error) {
        if (error instanceof CustomExceptions.ChatQuotaExceededException
                || error instanceof CustomExceptions.ChatUnavailableException) {
            busyUntil.set(Instant.now().plus(COOLDOWN));
        }
    }

    public long busyFor() {
        Instant until = busyUntil.get();
        if (until == null) return 0;
        return Math.max(0, Duration.between(Instant.now(), until).toSeconds());
    }

}