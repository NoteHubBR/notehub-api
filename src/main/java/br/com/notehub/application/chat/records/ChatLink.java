package br.com.notehub.application.chat.records;

import br.com.notehub.application.chat.enums.ChatLinkType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A link suggested by the assistant.")
public record ChatLink(

        @Schema(
                description = "HELP: `target` is a section id of the help page. NOTE: `target` is the full name of a note.",
                example = "NOTE"
        )
        ChatLinkType type,

        @Schema(
                description = "Help section id (HELP) or note full name (NOTE).",
                example = "notehub/nota"
        )
        String target

) {
}