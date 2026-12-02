package br.com.notehub.application.chat;

import br.com.notehub.application.chat.enums.HelpSection;
import br.com.notehub.application.chat.records.ChatLink;
import br.com.notehub.domain.note.NoteAccessPolicy;
import br.com.notehub.domain.note.NoteRepository;
import br.com.notehub.domain.user.User;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChatLinkResolver {

    private final NoteRepository noteRepository;
    private final NoteAccessPolicy accessPolicy;

    private static final int MAX_LINKS = 3;

    private boolean isValid(User requesting, ChatLink link) {
        return switch (link.type()) {
            case HELP -> HelpSection.exists(link.target());
            case NOTE -> noteRepository.findByFullName(link.target())
                    .filter(note -> !note.isEncrypted())
                    .filter(note -> accessPolicy.canRead(requesting, note))
                    .isPresent();
        };
    }

    @Transactional(readOnly = true)
    public List<ChatLink> resolve(@Nullable User requesting, @Nullable List<ChatLink> links) {
        if (links == null) return List.of();
        return links.stream()
                .filter(l -> l != null && l.type() != null && l.target() != null)
                .distinct()
                .filter(l -> isValid(requesting, l))
                .limit(MAX_LINKS)
                .toList();
    }

}