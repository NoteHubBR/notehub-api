package br.com.notehub.application.dto.response.chat;

import br.com.notehub.application.chat.enums.ChatStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Current availability of the assistant.")
public record ChatHealthRES(

        @Schema(
                description = "`online` when no recent failure was seen, `busy` while the assistant is cooling down after a usage limit or overload error.",
                example = "busy", allowableValues = {"online", "busy"}
        )
        ChatStatus status,

        @Schema(
                description = "Seconds to wait before checking again. 0 when the status is `online`.",
                example = "42", minimum = "0"
        )
        long retryAfterSeconds

) {
}