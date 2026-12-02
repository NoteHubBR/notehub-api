package br.com.notehub.application.controller.chat;

import br.com.notehub.application.chat.ChatService;
import br.com.notehub.application.dto.request.chat.ChatREQ;
import br.com.notehub.application.dto.response.chat.ChatRES;
import com.auth0.jwt.JWT;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService service;

    private UUID getSubject(String bearerToken) {
        if (bearerToken == null) return null;
        String idFromToken = JWT.decode(bearerToken.replace("Bearer ", "")).getSubject();
        return UUID.fromString(idFromToken);
    }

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