package br.com.notehub.domain.note;

import br.com.notehub.domain.follow.FollowService;
import br.com.notehub.domain.user.User;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class NoteAccessPolicy {

    private final FollowService followService;

    public boolean canRead(@Nullable User requesting, Note note) {
        User author = note.getUser();
        if (author == null) return true;
        boolean isOwner = requesting != null && Objects.equals(requesting.getId(), author.getId());
        if (note.isHidden() && !isOwner) return false;
        try {
            followService.validateBidirectionalFollowAccess(requesting, author);
            return true;
        } catch (AccessDeniedException e) {
            return false;
        }
    }

}