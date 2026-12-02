package br.com.pix.ledger.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank String ispb,
        @NotBlank String accountNumber,
        @NotNull BigDecimal initialBalance
) {
}