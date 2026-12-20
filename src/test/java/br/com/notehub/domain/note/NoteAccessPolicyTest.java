package br.com.notehub.domain.note;

import br.com.notehub.domain.follow.FollowService;
import br.com.notehub.domain.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteAccessPolicyTest {

    @InjectMocks
    private NoteAccessPolicy policy;

    @Mock
    private FollowService followService;

    private User owner;
    private User visitor;
    private Note note;

    @BeforeEach
    void setup() {
        owner = User.signup("owner@notehub.com.br", "owner", "OWNER", "123");
        owner.setId(UUID.randomUUID());

        visitor = User.signup("visitor@notehub.com.br", "visitor", "VISITOR", "123");
        visitor.setId(UUID.randomUUID());

        note = new Note(owner, "my-note", null, "# md", false, false, false, null);
        note.setId(UUID.randomUUID());
    }

    @Test
    void shouldAllowRead_whenNoteIsOrphan() {
        note.setUser(null);

        assertThat(policy.canRead(null, note)).isTrue();
        verifyNoInteractions(followService);
    }

    @Test
    void shouldAllowRead_whenOwnerReadsOwnHiddenNote() {
        note.setHidden(true);

        assertThat(policy.canRead(owner, note)).isTrue();
    }

    @Test
    void shouldDenyRead_whenHiddenNoteBelongsToAnotherUser() {
        note.setHidden(true);

        assertThat(policy.canRead(visitor, note)).isFalse();
        verifyNoInteractions(followService);
    }

    @Test
    void shouldDenyRead_whenHiddenNoteAndRequestingIsAnonymous() {
        note.setHidden(true);

        assertThat(policy.canRead(null, note)).isFalse();
        verifyNoInteractions(followService);
    }

    @Test
    void shouldAllowRead_whenNoteIsPublicAndFollowValidationPasses() {
        assertThat(policy.canRead(visitor, note)).isTrue();
        verify(followService).validateBidirectionalFollowAccess(visitor, owner);
    }

    @Test
    void shouldAllowRead_whenAnonymousReadsPublicNoteFromPublicProfile() {
        assertThat(policy.canRead(null, note)).isTrue();
    }

    @Test
    void shouldDenyRead_whenPrivateProfileWithoutMutual() {
        doThrow(new AccessDeniedException("Não há vínculo bidirecional entre os usuários."))
                .when(followService).validateBidirectionalFollowAccess(visitor, owner);

        assertThat(policy.canRead(visitor, note)).isFalse();
    }

    @Test
    void shouldDenyRead_whenPrivateProfileAndRequestingIsAnonymous() {
        doThrow(new AccessDeniedException("Não há vínculo bidirecional entre os usuários."))
                .when(followService).validateBidirectionalFollowAccess(null, owner);

        assertThat(policy.canRead(null, note)).isFalse();
    }

}