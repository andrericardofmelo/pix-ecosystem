package br.com.pix.qrcode.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DynamicQrRequest(
        @NotBlank String key,
        @NotBlank String merchantName,
        @NotBlank String city,
        @NotNull @Positive BigDecimal amount,
        String txid
) {
}