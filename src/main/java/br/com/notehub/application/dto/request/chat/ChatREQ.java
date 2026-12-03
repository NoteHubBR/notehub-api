package br.com.notehub.application.dto.request.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

@Schema(description = "Message sent to the assistant.")
public record ChatREQ(

        @Schema(
                description = "The new message from the user.",
                example = "What is this note about?",
                maxLength = 2000
        )
        @NotBlank
        @Size(max = 2000)
        String message,

        @Schema(
                description = "Id of the note the user is reading. Send it in every request while the conversation is about that note.",
                example = "eed2706d-0934-4b5e-8183-58b38f04ba48",
                nullable = true
        )
        @Nullable
        UUID noteId,

        @Schema(
                description = "Previous messages, oldest first, alternating USER and ASSISTANT. Empty on the first message.",
                maxLength = 10
        )
        @Size(max = 10)
        List<@Valid ChatMessageREQ> history

) {
    public ChatREQ {
        history = history == null ? List.of() : history;
    }
}