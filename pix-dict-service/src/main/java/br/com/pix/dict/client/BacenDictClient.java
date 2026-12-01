package br.com.pix.dict.client;

import java.util.Map;

public interface BacenDictClient {

    DictEntryResponse lookup(String key);

    DictEntryResponse register(String key, RegisterKeyRequest request);

    void delete(String key);

    Map<String, String> openClaim(String key, String type);
}