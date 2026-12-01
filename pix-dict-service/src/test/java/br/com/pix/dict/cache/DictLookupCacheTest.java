package br.com.pix.dict.cache;

import br.com.pix.dict.client.DictEntryResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DictLookupCacheTest {

    @Test
    void storesAndReturnsEntry() {
        DictLookupCache cache = new DictLookupCache(60);
        DictEntryResponse entry = new DictEntryResponse("k", "EVP", "1", "1", "123", "n", "1");
        cache.put("k", entry);

        assertTrue(cache.get("k").isPresent());
        assertFalse(cache.get("other").isPresent());
    }
}