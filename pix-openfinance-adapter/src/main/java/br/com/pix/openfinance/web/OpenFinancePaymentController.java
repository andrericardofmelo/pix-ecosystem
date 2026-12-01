package br.com.pix.openfinance.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/openfinance/v1")
public class OpenFinancePaymentController {

    private final RestClient gatewayClient;

    public OpenFinancePaymentController(@Value("${pix.clients.gateway-url:http://localhost:8080}") String gatewayUrl) {
        this.gatewayClient = RestClient.builder().baseUrl(gatewayUrl).build();
    }

    @PostMapping("/pix/payments")
    public String initiate(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                           @RequestBody Map<String, Object> openFinancePayload) {
        Map<String, Object> pixBody = Map.of(
                "payerIspb", openFinancePayload.getOrDefault("debtorIspb", "12345678"),
                "payerAccount", openFinancePayload.get("debtorAccount"),
                "payeeKey", openFinancePayload.get("creditorKey"),
                "amount", openFinancePayload.get("amount"),
                "priority", openFinancePayload.getOrDefault("priority", "PAGPRI")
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
}