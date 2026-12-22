package br.com.notehub.infra.ai.chat.error;

import br.com.notehub.infra.exception.CustomExceptions;
import com.google.genai.errors.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GeminiErrorTranslator {

    private RuntimeException fromCode(int code, String message) {
        return switch (code) {
            case 429 -> new CustomExceptions.ChatQuotaExceededException();
            case 500, 503 -> new CustomExceptions.ChatUnavailableException();
            case 400 -> message.toLowerCase().contains("token")
                    ? new CustomExceptions.ChatTooLongException()
                    : null;
            default -> null;
        };
    }

    public RuntimeException translate(RuntimeException original) {
        int depth = 0;
        for (Throwable t = original; t != null && depth < 10; t = t.getCause(), depth++) {
            log.debug("Cadeia de erro do chat [{}]: {}", depth, t.getClass().getName());
            if (t instanceof ApiException api) {
                RuntimeException mapped = fromCode(api.code(), String.valueOf(api.getMessage()));
                if (mapped != null) return mapped;
            }
        }
        assert original != null;
        String msg = String.valueOf(original.getMessage());
        if (msg.contains("RESOURCE_EXHAUSTED") || msg.contains("429")) return new CustomExceptions.ChatQuotaExceededException();
        if (msg.contains("UNAVAILABLE") || msg.contains("503")) return new CustomExceptions.ChatUnavailableException();
        return original;
    }

}