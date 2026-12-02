package br.com.pix.gateway.idempotency;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Document("idempotency_records")
@CompoundIndex(name = "channel_client_key", def = "{'channel': 1, 'clientId': 1, 'idempotencyKey': 1}", unique = true)
public class IdempotencyRecord {

    @Id
    private String id;
    private String channel;
    private String clientId;
    private String idempotencyKey;
    private String responseBody;
    private int httpStatus;
    private Instant expiresAt;
}