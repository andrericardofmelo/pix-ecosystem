package br.com.pix.orchestrator.service;

import br.com.pix.orchestrator.domain.OutboxEvent;
import br.com.pix.orchestrator.repo.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository, KafkaTemplate<String, Object> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void enqueue(String topic, Object payload) {
        OutboxEvent event = new OutboxEvent();
        event.setTopic(topic);
        try {
            event.setPayloadJson(objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        event.setPublished(false);
        event.setCreatedAt(java.time.Instant.now());
        outboxEventRepository.save(event);
    }

    @Scheduled(fixedDelayString = "${pix.outbox.poll-ms:1000}")
    public void publishPending() {
        for (OutboxEvent event : outboxEventRepository.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            try {
                Object payload = objectMapper.readValue(event.getPayloadJson(), Object.class);
                kafkaTemplate.send(event.getTopic(), payload);
                event.setPublished(true);
                outboxEventRepository.save(event);
            } catch (Exception ignored) {
                // retry on next tick
            }
        }
    }
}