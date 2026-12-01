package br.com.pix.mock.dict.domain;

import java.time.Instant;

public record DictKeyEntry(
        String key,
        String keyType,
        String accountNumber,
        String branch,
        String ispb,
        String ownerName,
        String ownerTaxId,
        Instant createdAt,
        String claimStatus
) {
}