package com.technonext.driver_priority_engine.config.kafkaConfig;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapAddress;

    private final KafkaConsumerConfigData configData;

    public KafkaConsumerConfig(KafkaConsumerConfigData configData) {
        this.configData = configData;
    }

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {

        Map<String, Object> props = new HashMap<>();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, configData.getGroupId());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, configData.getSessionTimeoutMs());
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, configData.getHeartbeatIntervalMs());
        props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, configData.getMaxPollIntervalMs());
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, configData.getMaxPollRecords());
        props.put(ConsumerConfig.MAX_PARTITION_FETCH_BYTES_CONFIG,
                configData.getMaxPartitionFetchBytesDefault()
                        * configData.getMaxPartitionFetchBytesBoostFactor());

        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, configData.getEnableAutoCommit());

        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, configData.getAutoOffsetReset());

        return new DefaultKafkaConsumerFactory<>(props);
    }


    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String>
    kafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory());
        factory.setBatchListener(configData.getBatchListener());
        factory.setConcurrency(configData.getConcurrencyLevel());
        factory.setAutoStartup(configData.getAutoStartup());

        factory.getContainerProperties()
                .setPollTimeout(configData.getPollTimeoutMs());

        if (configData.getAckMode() != null) {
            factory.getContainerProperties().setAckMode(
                    ContainerProperties.AckMode.valueOf(configData.getAckMode()));
        }

        factory.setCommonErrorHandler(new GlobalKafkaErrorHandler());

        return factory;
    }
}

