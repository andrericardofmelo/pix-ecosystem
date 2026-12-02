package br.com.pix.orchestrator.web.dto;

import br.com.pix.common.spi.PaymentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PayRequest(
        @NotBlank String payerIspb,
        @NotBlank String payerAccount,
        @NotBlank String payeeKey,
        @NotNull @Positive BigDecimal amount,
        PaymentPriority priority
) {
}