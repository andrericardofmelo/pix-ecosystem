package br.com.pix.dict.service;

import br.com.pix.common.error.PixException;
import br.com.pix.dict.cache.DictLookupCache;
import br.com.pix.dict.client.BacenDictClient;
import br.com.pix.dict.client.DictEntryResponse;
import br.com.pix.dict.client.RegisterKeyRequest;
import br.com.pix.dict.repo.DictKeyRepository;
import br.com.pix.observability.PixMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DictKeyServiceTest {

    @Mock
    private BacenDictClient bacenDictClient;
    @Mock
    private DictLookupCache cache;
    @Mock
    private DictKeyRepository repository;
    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock
    private PixMetrics metrics;

    private DictKeyService service;

    @BeforeEach
    void setUp() {
        service = new DictKeyService(bacenDictClient, cache, repository, kafkaTemplate, metrics);
    }

    @Test
    void lookupUsesCacheWhenPresent() {
        DictEntryResponse cached = new DictEntryResponse("k", "EMAIL", "1", "1", "123", "n", "1");
        when(cache.get("user@x.com")).thenReturn(Optional.of(cached));

        assertEquals(cached, service.lookup("user@x.com"));

        verify(metrics).dictCacheHit();
        verify(bacenDictClient, never()).lookup(eq("user@x.com"));
    }

    @Test
    void lookupFetchesBacenOnMiss() {
        DictEntryResponse response = new DictEntryResponse("user@x.com", "EMAIL", "1", "1", "123", "n", "1");
        when(cache.get("user@x.com")).thenReturn(Optional.empty());
        when(bacenDictClient.lookup("user@x.com")).thenReturn(response);

        assertEquals(response, service.lookup("user@x.com"));
        verify(cache).put("user@x.com", response);
    }

    @Test
    void lookupThrowsWhenBacenFails() {
        when(cache.get("missing")).thenReturn(Optional.empty());
        when(bacenDictClient.lookup("missing")).thenThrow(new RuntimeException("404"));

        assertThrows(PixException.class, () -> service.lookup("missing"));
    }

    @Test
    void registerPublishesEvent() {
        RegisterKeyRequest req = new RegisterKeyRequest("1", "1", "123", "nome", "111");
        DictEntryResponse response = new DictEntryResponse("k", "CPF", "1", "1", "123", "nome", "111");
        when(bacenDictClient.register("k", req)).thenReturn(response);
        when(repository.findByKeyValue("k")).thenReturn(Optional.empty());
        when(repository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(i -> i.getArgument(0));

        service.register("k", req);

        verify(kafkaTemplate).send(eq(br.com.pix.common.kafka.PixTopics.DICT_EVENTS), org.mockito.ArgumentMatchers.any());
    }
}