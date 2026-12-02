package br.com.pix.qrcode.web.dto;

import jakarta.validation.constraints.NotBlank;

public record StaticQrRequest(
        @NotBlank String key,
        @NotBlank String merchantName,
        @NotBlank String city
) {
}