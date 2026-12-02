package br.com.pix.orchestrator.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Document("outbox_events")
public class OutboxEvent {

    @Id
    private String id;
    private String topic;
    private String payloadJson;
    private boolean published;
    private Instant createdAt;
}