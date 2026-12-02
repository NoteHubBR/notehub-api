package br.com.notehub.application.dto.request.chat;

import br.com.notehub.application.chat.enums.ChatRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatMessageREQ(

        @NotNull ChatRole role,

        @NotBlank
        @Size(max = 2000)
        String content

) {
}