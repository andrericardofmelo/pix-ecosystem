package br.com.pix.dict.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
@ConditionalOnProperty(name = "pix.bacen.dict.mode", havingValue = "http", matchIfMissing = true)
public class HttpBacenDictClient implements BacenDictClient {

    private final RestClient client;

    public HttpBacenDictClient(@Value("${pix.bacen.dict.base-url:http://localhost:8443}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public DictEntryResponse lookup(String key) {
        return client.get().uri("/api/v2/entries/{key}", key).retrieve().body(DictEntryResponse.class);
    }

    @Override
    public DictEntryResponse register(String key, RegisterKeyRequest request) {
        return client.put().uri("/api/v2/entries/{key}", key).body(request).retrieve().body(DictEntryResponse.class);
    }

    @Override
    public void delete(String key) {
        client.delete().uri("/api/v2/entries/{key}", key).retrieve().toBodilessEntity();
    }

    @Override
    public DictClaimResponse openClaim(String key, String type) {
        return client.post()
                .uri("/api/v2/claims")
                .body(Map.of("key", key, "type", type))
                .retrieve()
                .body(DictClaimResponse.class);
    }
}