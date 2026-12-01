package br.com.pix.dict.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DictEntryResponse(
        String key,
        String keyType,
        String accountNumber,
        String branch,
        String ispb,
        String ownerName,
        String ownerTaxId
) {
}