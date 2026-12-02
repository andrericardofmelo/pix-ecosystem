package br.com.pix.dict.service;

import br.com.pix.common.error.PixErrorCode;
import br.com.pix.common.error.PixException;
import br.com.pix.common.events.PixEventTypes;
import br.com.pix.common.kafka.PixTopics;
import br.com.pix.dict.cache.DictLookupCache;
import br.com.pix.dict.client.BacenDictClient;
import br.com.pix.dict.client.DictClaimResponse;
import br.com.pix.dict.client.DictEntryResponse;
import br.com.pix.dict.client.RegisterKeyRequest;
import br.com.pix.dict.domain.DictKeyDocument;
import br.com.pix.dict.repo.DictKeyRepository;
import br.com.pix.observability.PixMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DictKeyService {

    private final BacenDictClient bacenDictClient;
    private final DictLookupCache cache;
    private final DictKeyRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PixMetrics metrics;

    public DictEntryResponse lookup(String key) {
        var cached = cache.get(key);
        if (cached.isPresent()) {
            metrics.dictCacheHit();
            return cached.get();
        }
        metrics.dictCacheMiss();
        try {
            DictEntryResponse response = bacenDictClient.lookup(key);
            cache.put(key, response);
            return response;
        } catch (Exception e) {
            throw new PixException(PixErrorCode.DICT_KEY_NOT_FOUND, "Chave nao encontrada no DICT");
        }
    }

    public DictEntryResponse register(String key, RegisterKeyRequest request) {
        DictEntryResponse response = bacenDictClient.register(key, request);
        DictKeyDocument doc = repository.findByKeyValue(key).orElse(new DictKeyDocument());
        doc.setKeyValue(key);
        doc.setKeyType(response.keyType());
        doc.setAccountNumber(response.accountNumber());
        doc.setBranch(response.branch());
        doc.setIspb(response.ispb());
        doc.setOwnerName(response.ownerName());
        doc.setUpdatedAt(Instant.now());
        repository.save(doc);
        cache.put(key, response);
        kafkaTemplate.send(PixTopics.DICT_EVENTS, Map.of(
                "type", PixEventTypes.DICT_KEY_REGISTERED,
                "key", key,
                "ispb", response.ispb()
        ));
        return response;
    }

    public DictClaimResponse openClaim(String key, String type) {
        return bacenDictClient.openClaim(key, type);
    }
}