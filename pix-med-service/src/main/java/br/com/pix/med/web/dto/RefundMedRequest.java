package br.com.pix.med.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RefundMedRequest(
        @NotBlank String ispb,
        @NotBlank String account
) {
}