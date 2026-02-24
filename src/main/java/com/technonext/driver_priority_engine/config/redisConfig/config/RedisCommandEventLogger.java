package com.technonext.driver_priority_engine.config.redisConfig.config;

import io.lettuce.core.event.Event;
import io.lettuce.core.event.command.CommandFailedEvent;
import io.lettuce.core.event.command.CommandSucceededEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

public class RedisCommandEventLogger implements Consumer<Event> {

    private static final Logger log = LoggerFactory.getLogger(RedisCommandEventLogger.class);
    private final long slowThresholdMs;

    public RedisCommandEventLogger(RedisProperties redisProperties) {
        this.slowThresholdMs = redisProperties.getLettuce().getSlowCommandThresholdMs();
    }

    @Override
    public void accept(Event event) {
        if (event instanceof CommandSucceededEvent e) {
            long duration = e.getDuration().toMillis();
            if (duration >= slowThresholdMs) {
                log.warn("SLOW REDIS | cmd={} | duration={}ms | threshold={}ms",
                        e.getCommand().getType(), duration, slowThresholdMs);
            }
        }
        if (event instanceof CommandFailedEvent e) {
            log.error("REDIS FAIL | cmd={} | cause={}",
                    e.getCommand().getType(), e.getCause().toString(), e.getCause());
        }
    }
}