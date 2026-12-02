package br.com.pix.openfinance.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.openfinance.web.dto.OpenFinancePaymentRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Objects;

@RestController
@RequestMapping("/openfinance/v1")
public class OpenFinancePaymentController {

    private final RestClient gatewayClient;

    public OpenFinancePaymentController(@Value("${pix.clients.gateway-url:http://localhost:8080}") String gatewayUrl) {
        this.gatewayClient = RestClient.builder().baseUrl(gatewayUrl).build();
    }

    @PostMapping("/pix/payments")
    public String initiate(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody OpenFinancePaymentRequest request) {
        var pixBody = new GatewayPayPayload(
                Objects.requireNonNullElse(request.debtorIspb(), "12345678"),
                request.debtorAccount(),
                request.creditorKey(),
                request.amount(),
                Objects.requireNonNullElse(request.priority(), PaymentPriority.PAGPRI)
        );
        return gatewayClient.post()
                .uri("/v1/open-finance/pix/payments")
                .headers(h -> {
                    if (idempotencyKey != null) {
                        h.set("Idempotency-Key", idempotencyKey);
                    }
                    h.set("X-Client-Id", "open-finance");
                })
                .body(pixBody)
                .retrieve()
                .body(String.class);
    }

    private record GatewayPayPayload(
            String payerIspb,
            String payerAccount,
            String payeeKey,
            java.math.BigDecimal amount,
            PaymentPriority priority
    ) {
    }
}