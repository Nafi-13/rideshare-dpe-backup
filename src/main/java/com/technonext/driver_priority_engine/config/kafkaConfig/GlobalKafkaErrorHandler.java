package com.technonext.driver_priority_engine.config.kafkaConfig;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.MessageListenerContainer;

public class GlobalKafkaErrorHandler implements CommonErrorHandler {
    private static final Logger errorLogger = LoggerFactory.getLogger("errorLogger");
    private static final Logger kafkaErrorLogger = LoggerFactory.getLogger("kafkaErrorLogger");


    @Override
    public boolean handleOne(Exception thrownException, ConsumerRecord<?, ?> record, Consumer<?, ?> consumer, MessageListenerContainer container) {
        errorLogger.error("Kafka Consumer Error: Topic={}, Partition={}, Offset={}",
                record.topic(), record.partition(), record.offset(), thrownException);
        return false; // for not retrying
    }


    @Override
    public void handleOtherException(Exception thrownException, Consumer<?, ?> consumer, MessageListenerContainer container, boolean recoverable) {
        errorLogger.error("Unhandled Kafka Consumer Error (Recoverable: " + recoverable + ")", thrownException);
    }
}
