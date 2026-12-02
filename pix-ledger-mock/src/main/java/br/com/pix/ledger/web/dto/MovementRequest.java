package br.com.pix.ledger.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MovementRequest(
        @NotBlank String ispb,
        @NotBlank String accountNumber,
        @NotNull @Positive BigDecimal amount
) {
}