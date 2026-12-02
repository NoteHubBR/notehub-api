package br.com.notehub.application.dto.request.chat;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record ChatREQ(

        @NotBlank
        @Size(max = 2000)
        String message,

        @Nullable
        UUID noteId,

        @Size(max = 10)
        List<@Valid ChatMessageREQ>
        history

) {
    public ChatREQ {
        history = history == null ? List.of() : history;
    }
}