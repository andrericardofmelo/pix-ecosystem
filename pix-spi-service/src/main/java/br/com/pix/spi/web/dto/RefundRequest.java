package br.com.pix.spi.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RefundRequest(
        @NotBlank String ispb,
        @NotBlank String msgId,
        @NotBlank String endToEndId,
        @NotBlank String originalEndToEndId,
        @NotNull @Positive BigDecimal amount
) {
}