package br.com.notehub.application.chat;

import br.com.notehub.application.chat.enums.ChatRole;
import br.com.notehub.application.chat.enums.ChatStatus;
import br.com.notehub.application.chat.records.ChatAnswer;
import br.com.notehub.application.dto.request.chat.ChatMessageREQ;
import br.com.notehub.application.dto.request.chat.ChatREQ;
import br.com.notehub.application.dto.response.chat.ChatHealthRES;
import br.com.notehub.application.dto.response.chat.ChatRES;
import br.com.notehub.domain.note.Note;
import br.com.notehub.domain.note.NoteAccessPolicy;
import br.com.notehub.domain.note.NoteRepository;
import br.com.notehub.domain.user.User;
import br.com.notehub.domain.user.UserRepository;
import br.com.notehub.infra.ai.chat.error.GeminiErrorTranslator;
import br.com.notehub.infra.ai.chat.health.ChatHealthMonitor;
import br.com.notehub.infra.ai.chat.tools.NoteSearchTools;
import br.com.notehub.infra.exception.CustomExceptions;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final NoteAccessPolicy accessPolicy;
    private final ChatLinkResolver linkResolver;
    private final GeminiErrorTranslator errorTranslator;
    private final ChatHealthMonitor healthMonitor;
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    private static final int MAX_NOTE_CHARS = 8000;

    private ChatAnswer ask(User user, List<Message> messages) {
        BeanOutputConverter<ChatAnswer> converter = new BeanOutputConverter<>(ChatAnswer.class);
        List<Message> prepared = new ArrayList<>(messages);
        UserMessage last = (UserMessage) prepared.removeLast();
        prepared.add(new UserMessage(last.getText() + "\n\n" + converter.getFormat()));
        try {
            String raw = chatClient.prompt()
                    .messages(prepared)
                    .toolContext(Map.of(NoteSearchTools.USER_ID_KEY, user.getId().toString()))
                    .call()
                    .content();
            healthMonitor.recordSuccess();
            return parse(converter, raw);
        } catch (CustomExceptions.ChatUnavailableException e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("Falha na chamada ao modelo", e);
            RuntimeException translated = errorTranslator.translate(e);
            healthMonitor.recordFailure(translated);
            throw translated;
        }
    }

    private ChatAnswer parse(BeanOutputConverter<ChatAnswer> converter, String raw) {
        if (raw == null || raw.isBlank()) throw new CustomExceptions.ChatUnavailableException();
        try {
            ChatAnswer answer = converter.convert(raw);
            if (answer.message() != null) return answer;
        } catch (RuntimeException e) {
            log.warn("Resposta fora do formato JSON, usando como texto puro");
        }
        if (raw.stripLeading().startsWith("{")) throw new CustomExceptions.ChatUnavailableException();
        return new ChatAnswer(raw.trim(), List.of());
    }

    private List<Message> toMessages(List<ChatMessageREQ> history) {
        return history.stream()
                .map(m -> m.role() == ChatRole.USER
                        ? (Message) new UserMessage(m.content())
                        : new AssistantMessage(asJson(m.content())))
                .toList();
    }

    private String asJson(String content) {
        try {
            return objectMapper.writeValueAsString(new ChatAnswer(content, List.of()));
        } catch (JsonProcessingException e) {
            return content;
        }
    }

    private String noteContext(User user, @Nullable UUID noteId) {

        if (noteId == null) return "";

        Note note = noteRepository.findNote(noteId).orElseThrow(EntityNotFoundException::new);
        if (!accessPolicy.canRead(user, note)) throw new AccessDeniedException("Usuário sem permissão.");

        if (note.isEncrypted()) {
            return "<current_note fullName=\"%s\" encrypted=\"true\">content unavailable</current_note>\n\n"
                    .formatted(note.getFullName());
        }

        String markdown = note.getMarkdown() == null ? "" : note.getMarkdown();
        if (markdown.length() > MAX_NOTE_CHARS) markdown = markdown.substring(0, MAX_NOTE_CHARS);
        markdown = markdown.replace("</current_note>", "");

        return """
                <current_note fullName="%s" name="%s">
                %s
                </current_note>
                
                """.formatted(note.getFullName(), note.getName(), markdown);

    }

    private static final Pattern CURRENT_NOTE = Pattern.compile(
            "\\b(esta|essa|desta|dessa|nesta|nessa)\\s+nota\\b|\\bthis\\s+note\\b",
            Pattern.CASE_INSENSITIVE);

    private boolean refersToCurrentNote(String message) {
        return CURRENT_NOTE.matcher(message).find();
    }

    public ChatHealthRES health(UUID idFromToken) {
        User user = userRepository.findById(idFromToken).orElseThrow(EntityNotFoundException::new);
        if (!user.canUseChat()) throw new CustomExceptions.ChatNotAllowedException();
        long busyFor = healthMonitor.busyFor();
        return busyFor > 0
                ? new ChatHealthRES(ChatStatus.BUSY, busyFor)
                : new ChatHealthRES(ChatStatus.ONLINE, 0);
    }

    public ChatRES chat(UUID idFromToken, ChatREQ req) {
        User user = userRepository.findById(idFromToken).orElseThrow(EntityNotFoundException::new);
        if (!user.canUseChat()) throw new CustomExceptions.ChatNotAllowedException();
        if (req.noteId() == null && refersToCurrentNote(req.message())) throw new CustomExceptions.ChatNoteRequiredException();
        List<Message> messages = new ArrayList<>(toMessages(req.history()));
        messages.add(new UserMessage(noteContext(user, req.noteId()) + req.message()));
        ChatAnswer answer = ask(user, messages);
        return new ChatRES(answer.message(), linkResolver.resolve(user, answer.links()));
    }

}