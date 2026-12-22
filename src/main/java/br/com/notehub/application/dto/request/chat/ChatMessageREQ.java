package br.com.notehub.application.dto.request.chat;

import br.com.notehub.application.chat.enums.ChatRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "A previous message of the conversation.")
public record ChatMessageREQ(

        @Schema(description = "Who wrote the message.", example = "USER")
        @NotNull
        ChatRole role,

        @Schema(
                description = "Text of the message. For ASSISTANT, the `message` returned by a previous answer.",
                example = "What is this note about?",
                maxLength = 2000
        )
        @NotBlank
        @Size(max = 2000)
        String content

) {
}