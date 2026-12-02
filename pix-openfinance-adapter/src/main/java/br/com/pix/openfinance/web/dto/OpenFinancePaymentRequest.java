package br.com.pix.openfinance.web.dto;

import br.com.pix.common.spi.PaymentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OpenFinancePaymentRequest(
        String debtorIspb,
        @NotBlank String debtorAccount,
        @NotBlank String creditorKey,
        @NotNull @Positive BigDecimal amount,
        PaymentPriority priority
) {
}