package br.com.pix.gateway.idempotency;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface IdempotencyRepository extends MongoRepository<IdempotencyRecord, String> {

    Optional<IdempotencyRecord> findByChannelAndClientIdAndIdempotencyKey(String channel, String clientId, String key);
}