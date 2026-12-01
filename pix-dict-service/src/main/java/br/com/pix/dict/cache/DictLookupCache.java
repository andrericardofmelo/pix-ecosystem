package br.com.pix.dict.cache;

import br.com.pix.dict.client.DictEntryResponse;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Component
public class DictLookupCache {

    private final Cache<String, DictEntryResponse> cache;

    public DictLookupCache(@Value("${pix.dict.cache.ttl-seconds:300}") long ttlSeconds) {
        this.cache = CacheBuilder.newBuilder()
                .maximumSize(50_000)
                .expireAfterWrite(ttlSeconds, TimeUnit.SECONDS)
                .build();
    }

    public Optional<DictEntryResponse> get(String key) {
        return Optional.ofNullable(cache.getIfPresent(key));
    }

    public void put(String key, DictEntryResponse response) {
        cache.put(key, response);
    }

    public void invalidate(String key) {
        cache.invalidate(key);
    }
}