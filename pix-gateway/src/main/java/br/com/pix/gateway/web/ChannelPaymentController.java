package br.com.pix.gateway.web;

import br.com.pix.gateway.idempotency.IdempotencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/v1/{channel}/pix")
public class ChannelPaymentController {

    private final RestClient orchestratorClient;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public ChannelPaymentController(
            @Value("${pix.clients.orchestrator-url:http://localhost:8081}") String orchestratorUrl,
            IdempotencyService idempotencyService,
            ObjectMapper objectMapper) {
        this.orchestratorClient = RestClient.builder().baseUrl(orchestratorUrl).build();
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/payments")
    public ResponseEntity<String> createPayment(
            @PathVariable String channel,
            @RequestHeader(value = "X-Client-Id", defaultValue = "default") String clientId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Map<String, Object> body) throws Exception {

        if (idempotencyKey != null) {
            IdempotencyService.CachedResponse cached = idempotencyService.find(channel, clientId, idempotencyKey);
            if (cached != null) {
                return ResponseEntity.status(cached.status()).body(cached.body());
            }
        }

        Object response = orchestratorClient.post()
                .uri("/api/payments")
                .headers(h -> {
                    if (idempotencyKey != null) {
                        h.set("Idempotency-Key", idempotencyKey);
                    }
                })
                .body(body)
                .retrieve()
                .body(Object.class);

        String json = objectMapper.writeValueAsString(response);
        if (idempotencyKey != null) {
            idempotencyService.store(channel, clientId, idempotencyKey, response, 200);
        }
        return ResponseEntity.ok(json);
    }
}