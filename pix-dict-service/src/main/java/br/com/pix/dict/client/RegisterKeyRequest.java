package br.com.pix.dict.client;

public record RegisterKeyRequest(
        String accountNumber,
        String branch,
        String ispb,
        String ownerName,
        String ownerTaxId
) {
}