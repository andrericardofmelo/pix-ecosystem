package br.com.pix.dict.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import static br.com.pix.common.kafka.PixTopics.DICT_EVENTS;

@Configuration
public class KafkaProducerConfig {

    @Bean
    public NewTopic dictEventsTopic() {
        return TopicBuilder.name(DICT_EVENTS).partitions(6).replicas(1).build();
    }
}