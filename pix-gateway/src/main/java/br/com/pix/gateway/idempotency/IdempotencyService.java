package br.com.pix.gateway.idempotency;

import br.com.pix.observability.PixMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final PixMetrics metrics;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRepository repository, PixMetrics metrics, ObjectMapper objectMapper) {
        this.repository = repository;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    public CachedResponse find(String channel, String clientId, String key) {
        return repository.findByChannelAndClientIdAndIdempotencyKey(channel, clientId, key)
                .filter(r -> r.getExpiresAt().isAfter(Instant.now()))
                .map(r -> {
                    metrics.idempotencyReplay();
                    return new CachedResponse(r.getResponseBody(), r.getHttpStatus());
                })
                .orElse(null);
    }

    public void store(String channel, String clientId, String key, Object body, int status) {
        try {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setChannel(channel);
            record.setClientId(clientId);
            record.setIdempotencyKey(key);
            record.setResponseBody(objectMapper.writeValueAsString(body));
            record.setHttpStatus(status);
            record.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS));
            repository.save(record);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public record CachedResponse(String body, int status) {
    }
}