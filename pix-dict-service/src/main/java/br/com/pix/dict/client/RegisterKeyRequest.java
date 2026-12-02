package br.com.pix.dict.client;

import jakarta.validation.constraints.NotBlank;

public record RegisterKeyRequest(
        @NotBlank String accountNumber,
        @NotBlank String branch,
        @NotBlank String ispb,
        @NotBlank String ownerName,
        @NotBlank String ownerTaxId
) {
}