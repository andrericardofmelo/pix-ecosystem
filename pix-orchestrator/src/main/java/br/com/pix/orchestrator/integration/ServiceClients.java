package br.com.pix.orchestrator.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class ServiceClients {

    private final RestClient dictClient;
    private final RestClient spiClient;
    private final RestClient ledgerClient;

    public ServiceClients(
            @Value("${pix.clients.dict-url:http://localhost:8082}") String dictUrl,
            @Value("${pix.clients.spi-url:http://localhost:8083}") String spiUrl,
            @Value("${pix.clients.ledger-url:http://localhost:8086}") String ledgerUrl) {
        this.dictClient = RestClient.builder().baseUrl(dictUrl).build();
        this.spiClient = RestClient.builder().baseUrl(spiUrl).build();
        this.ledgerClient = RestClient.builder().baseUrl(ledgerUrl).build();
    }

  @SuppressWarnings("unchecked")
    public Map<String, Object> lookupKey(String key) {
        return dictClient.get().uri("/api/dict/keys/{key}", key).retrieve().body(Map.class);
    }

    public void debit(String ispb, String account, BigDecimal amount) {
        ledgerClient.post().uri("/internal/ledger/debit")
                .body(Map.of("ispb", ispb, "accountNumber", account, "amount", amount))
                .retrieve().toBodilessEntity();
    }

    @SuppressWarnings("unchecked")
    public Map<String, String> sendPayment(Map<String, Object> body) {
        return spiClient.post().uri("/api/spi/payments").body(body).retrieve().body(Map.class);
    }
}