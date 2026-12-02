package br.com.pix.dict.client;

public interface BacenDictClient {

    DictEntryResponse lookup(String key);

    DictEntryResponse register(String key, RegisterKeyRequest request);

    void delete(String key);

    DictClaimResponse openClaim(String key, String type);
}