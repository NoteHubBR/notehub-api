package br.com.notehub.application.chat;

import br.com.notehub.application.chat.enums.ChatLinkType;
import br.com.notehub.application.chat.enums.HelpSection;
import br.com.notehub.application.chat.enums.RouteSection;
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
            case ROUTE -> RouteSection.exists(link.target());
            case NOTE -> noteRepository.findByFullName(link.target())
                    .filter(note -> !note.isEncrypted())
                    .filter(note -> accessPolicy.canRead(requesting, note))
                    .isPresent();
        };
    }

    private ChatLink normalize(ChatLink link) {
        if (link.type() != ChatLinkType.ROUTE) return link;
        String path = link.target().strip();
        if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
        return new ChatLink(link.type(), path);
    }

    @Transactional(readOnly = true)
    public List<ChatLink> resolve(@Nullable User requesting, @Nullable List<ChatLink> links) {
        if (links == null) return List.of();
        return links.stream()
                .filter(l -> l != null && l.type() != null && l.target() != null)
                .map(this::normalize)
                .distinct()
                .filter(l -> isValid(requesting, l))
                .limit(MAX_LINKS)
                .toList();
    }

}