package br.com.notehub.application.controller.chat;

import br.com.notehub.application.chat.ChatService;
import br.com.notehub.application.dto.request.chat.ChatREQ;
import br.com.notehub.application.dto.response.chat.ChatRES;
import com.auth0.jwt.JWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
@SecurityRequirement(name = "bearer-key")
@Tag(name = "Chat Controller", description = "Endpoints for the AI assistant. Available only to devs and sponsors.")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService service;

    private UUID getSubject(String bearerToken) {
        if (bearerToken == null) return null;
        String idFromToken = JWT.decode(bearerToken.replace("Bearer ", "")).getSubject();
        return UUID.fromString(idFromToken);
    }

    @Operation(
            summary = "Send a message to the assistant",
            description = """
                    Sends a message to the assistant and returns its answer. The assistant can answer questions about \
                    how NoteHub works, find public notes by meaning and explain the note the user is reading.
                    
                    The conversation is stateless: the server does not store messages. To keep the context, send the \
                    previous messages in `history`, in chronological order, alternating `USER` and `ASSISTANT` and \
                    starting with `USER`. The new message goes in `message`, never inside `history`.
                    
                    To ask about a note, send its `noteId` in every request. The note content is loaded again on each \
                    call and is not kept in `history`. The note must be readable by the user: hidden notes only for \
                    their owner, and notes from private profiles only for mutuals. Encrypted notes have no readable content.
                    
                    The `links` in the answer are validated by the server: help sections always exist, and notes exist \
                    and are readable by the user.
                    
                    Only users who are devs or sponsors can use this endpoint.
                    """
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Answer generated successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request body or the conversation is too long for the model.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "403", description = "Access token is invalid or missing, the user is not a dev or sponsor, or the user cannot read the note in `noteId`.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "404", description = "User or note not found.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "422", description = "Note id is required.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "429", description = "The assistant usage limit was exceeded. Try again later.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "500", description = "Internal server error.", content = @Content(examples = {})),
            @ApiResponse(responseCode = "503", description = "The assistant is temporarily unavailable. Try again in a few moments.", content = @Content(examples = {}))
    })
    @PostMapping("/chat")
    public ResponseEntity<ChatRES> chat(
            @Parameter(hidden = true) @RequestHeader("Authorization") String accessToken,
            @RequestBody
            @Valid ChatREQ req
    ) {
        UUID idFromToken = getSubject(accessToken);
        return ResponseEntity.status(HttpStatus.OK).body(service.chat(idFromToken, req));
    }

}