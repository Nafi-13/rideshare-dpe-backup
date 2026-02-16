package com.technonext.driver_priority_engine.config.kafkaConfig;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapAddress;

    private final KafkaProducerConfigData configData;

    public KafkaProducerConfig(KafkaProducerConfigData configData) {
        this.configData = configData;
    }


    @Bean
    public ProducerFactory<String, Object> producerFactory() {

        Map<String, Object> props = new HashMap<>();

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG,
                configData.getBatchSize() * configData.getBatchSizeBoostFactor());
        props.put(ProducerConfig.LINGER_MS_CONFIG, configData.getLingerMs());
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, configData.getCompressionType());
        props.put(ProducerConfig.ACKS_CONFIG, configData.getAcks());
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, configData.getRequestTimeoutMs());
        props.put(ProducerConfig.RETRIES_CONFIG, configData.getRetryCount());

        return new DefaultKafkaProducerFactory<>(props);
    }


    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}

