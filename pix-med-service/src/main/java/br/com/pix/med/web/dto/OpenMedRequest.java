package br.com.pix.med.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OpenMedRequest(
        @NotBlank String rootEndToEndId,
        @NotBlank String ispb,
        @NotBlank String account,
        @NotNull @Positive BigDecimal amount
) {
}