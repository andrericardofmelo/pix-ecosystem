package br.com.pix.gateway.idempotency;

import br.com.pix.observability.PixMetrics;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private IdempotencyRepository repository;
    @Mock
    private PixMetrics metrics;

    private IdempotencyService service;

    @BeforeEach
    void setUp() {
        service = new IdempotencyService(repository, metrics, new ObjectMapper());
    }

    @Test
    void findReturnsCachedWhenValid() {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setResponseBody("{\"ok\":true}");
        record.setHttpStatus(200);
        record.setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));
        when(repository.findByChannelAndClientIdAndIdempotencyKey("mobile", "c1", "k1"))
                .thenReturn(Optional.of(record));

        IdempotencyService.CachedResponse cached = service.find("mobile", "c1", "k1");

        assertEquals(200, cached.status());
        assertEquals("{\"ok\":true}", cached.body());
        verify(metrics).idempotencyReplay();
    }

    @Test
    void findIgnoresExpired() {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        when(repository.findByChannelAndClientIdAndIdempotencyKey("mobile", "c1", "k1"))
                .thenReturn(Optional.of(record));

        assertNull(service.find("mobile", "c1", "k1"));
    }
}