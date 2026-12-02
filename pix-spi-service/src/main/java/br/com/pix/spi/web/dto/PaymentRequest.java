package br.com.pix.spi.web.dto;

import br.com.pix.common.spi.PaymentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @NotBlank String ispb,
        @NotBlank String msgId,
        @NotBlank String endToEndId,
        @NotBlank String debtorIspb,
        @NotBlank String creditorIspb,
        @NotNull @Positive BigDecimal amount,
        @NotNull PaymentPriority priority
) {
}