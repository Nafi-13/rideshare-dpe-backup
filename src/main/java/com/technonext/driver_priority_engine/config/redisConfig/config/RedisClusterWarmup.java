package com.technonext.driver_priority_engine.config.redisConfig.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
@ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "cluster")
public class RedisClusterWarmup {

    private static final Logger logger = LoggerFactory.getLogger(RedisClusterWarmup.class);

    @Bean
    public CommandLineRunner warmupRedisCluster(RedisConnectionFactory connectionFactory) {
        return args -> {
            try {
                logger.info("Warming up Redis cluster connection...");
                connectionFactory.getConnection().ping();
                logger.info("Redis cluster connection warmed up successfully");
            } catch (Exception e) {
                logger.error("Failed to warm up Redis cluster connection", e);
            }
        };
    }
}
