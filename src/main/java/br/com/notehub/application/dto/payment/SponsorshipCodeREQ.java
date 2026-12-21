package br.com.notehub.application.dto.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SponsorshipCodeREQ(@NotBlank @Size(max = 64) String code) {
}