package br.com.pix.workers.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import static br.com.pix.common.kafka.PixTopics.*;

@Configuration
public class KafkaListenerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaListenerConfig.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaListenerConfig(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        DefaultErrorHandler handler = new DefaultErrorHandler((record, ex) -> {
            String dlq = record.topic() + ".dlq";
            kafkaTemplate.send(dlq, record.value());
            log.warn("Mensagem enviada para DLQ {}: {}", dlq, ex.getMessage());
        }, new FixedBackOff(1000L, 3));
        return handler;
    }

    @Bean
    public NewTopic paymentEventsDlq() {
        return TopicBuilder.name(PAYMENT_EVENTS + ".dlq").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic spiInboundDlq() {
        return TopicBuilder.name(SPI_INBOUND + ".dlq").partitions(3).replicas(1).build();
    }

    @KafkaListener(topics = PAYMENT_EVENTS, groupId = "pix-workers-payment")
    public void onPaymentEvent(ConsumerRecord<String, Object> record) {
        log.info("payment event: key={} value={}", record.key(), record.value());
    }

    @KafkaListener(topics = SPI_INBOUND, groupId = "pix-workers-spi")
    public void onSpiInbound(ConsumerRecord<String, Object> record) {
        log.info("spi inbound: {}", record.value());
    }

    @KafkaListener(topics = DICT_EVENTS, groupId = "pix-workers-dict")
    public void onDictEvents(ConsumerRecord<String, Object> record) {
        log.info("dict event: {}", record.value());
    }

    @KafkaListener(topics = MED_EVENTS, groupId = "pix-workers-med")
    public void onMedEvents(ConsumerRecord<String, Object> record) {
        log.info("med event: {}", record.value());
    }
}