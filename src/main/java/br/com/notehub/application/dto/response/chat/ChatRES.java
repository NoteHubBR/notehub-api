package br.com.notehub.application.dto.response.chat;

import br.com.notehub.application.chat.records.ChatLink;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Answer of the assistant.")
public record ChatRES(

        @Schema(description = "Text of the answer, in plain text.")
        String message,

        @Schema(description = "Links related to the answer. At most 3, all validated by the server.")
        List<ChatLink> links

) {
}