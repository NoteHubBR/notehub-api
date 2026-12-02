package br.com.notehub.application.chat;

import br.com.notehub.application.chat.enums.ChatRole;
import br.com.notehub.application.chat.records.ChatAnswer;
import br.com.notehub.application.dto.request.chat.ChatMessageREQ;
import br.com.notehub.application.dto.request.chat.ChatREQ;
import br.com.notehub.application.dto.response.chat.ChatRES;
import br.com.notehub.domain.note.Note;
import br.com.notehub.domain.note.NoteAccessPolicy;
import br.com.notehub.domain.note.NoteRepository;
import br.com.notehub.domain.user.User;
import br.com.notehub.domain.user.UserRepository;
import br.com.notehub.infra.ai.chat.error.GeminiErrorTranslator;
import br.com.notehub.infra.ai.chat.tools.NoteSearchTools;
import br.com.notehub.infra.exception.CustomExceptions;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final NoteAccessPolicy accessPolicy;
    private final ChatLinkResolver linkResolver;
    private final GeminiErrorTranslator errorTranslator;
    private final ChatClient chatClient;

    private static final int MAX_NOTE_CHARS = 8000;

    private ChatAnswer ask(User user, List<Message> messages) {
        try {
            ChatAnswer answer = chatClient.prompt()
                    .messages(messages)
                    .toolContext(Map.of(NoteSearchTools.USER_ID_KEY, user.getId().toString()))
                    .call()
                    .entity(ChatAnswer.class);
            if (answer == null || answer.message() == null) throw new CustomExceptions.ChatUnavailableException();
            return answer;
        } catch (CustomExceptions.ChatUnavailableException e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("Falha na chamada ao modelo", e);
            throw errorTranslator.translate(e);
        }
    }

    private List<Message> toMessages(List<ChatMessageREQ> history) {
        return history.stream()
                .map(m -> m.role() == ChatRole.USER
                        ? (Message) new UserMessage(m.content())
                        : new AssistantMessage(m.content()))
                .toList();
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
        markdown = markdown.replace("</current_note>", "");   // impede fechar o bloco antes da hora

        return """
                <current_note fullName="%s" name="%s">
                %s
                </current_note>
                
                """.formatted(note.getFullName(), note.getName(), markdown);

    }

    public ChatRES chat(UUID idFromToken, ChatREQ req) {
        User user = userRepository.findById(idFromToken).orElseThrow(EntityNotFoundException::new);
        if (!user.canUseChat()) throw new CustomExceptions.ChatNotAllowedException();
        List<Message> messages = new ArrayList<>(toMessages(req.history()));
        messages.add(new UserMessage(noteContext(user, req.noteId()) + req.message()));
        ChatAnswer answer = ask(user, messages);
        return new ChatRES(answer.message(), linkResolver.resolve(user, answer.links()));
    }

}