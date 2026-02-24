package com.technonext.driver_priority_engine.config.redisConfig.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/// Redis configuration properties.
/// All Redis-related configuration is externalized here.
@Data
@NoArgsConstructor
@Configuration
@ConfigurationProperties(prefix = "spring.data.redis")
public class RedisProperties {

    private String mode = "cluster";
    private String password = "redis123";
    private Duration timeout = Duration.ofSeconds(3);
    private Duration connectTimeout = Duration.ofSeconds(5);

    // Standalone settings
    private String host = "localhost";
    private int port = 6379;
    private int database = 0;

    // Nested configuration objects
    private Cluster cluster = new Cluster();
    private Lettuce lettuce = new Lettuce();
    private Cache cache = new Cache();
    private TransactionSupport enableTransactionSupport = new TransactionSupport();

    @Data
    @NoArgsConstructor
    public static class Cluster {
        private String nodes = "";
        private int maxRedirects = 3;
    }

    @Data
    @NoArgsConstructor
    public static class Lettuce {

        private int ioThreadPoolSize = 4;
        private int computationThreadPoolSize = 4;
        private Duration shutdownTimeout = Duration.ofMillis(200);
        private long slowCommandThresholdMs = 50;
        private boolean autoReconnect = true;
        private boolean pingBeforeActivateConnection = true;
        private boolean validateConnection = true;

        private Socket socket = new Socket();
        private Pool pool = new Pool();
        private ClusterConfig cluster = new ClusterConfig();
        private ShareNativeConnection shareNativeConnection = new ShareNativeConnection();

        @Data
        @NoArgsConstructor
        public static class Socket {
            private boolean keepAlive = true;
            private boolean tcpNoDelay = true;
        }

        @Data
        @NoArgsConstructor
        public static class Pool {

            private boolean enabled = true;
            private int maxActive = 20;
            private int maxIdle = 10;
            private int minIdle = 5;
            private Duration maxWait = Duration.ofMillis(2000);

            private boolean testOnBorrow = true;
            private boolean testOnReturn = false;
            private boolean testWhileIdle = true;

            private Duration minEvictableIdleTime = Duration.ofSeconds(60);
            private Duration timeBetweenEvictionRuns = Duration.ofSeconds(30);
            private int numTestsPerEvictionRun = 3;

            private boolean blockWhenExhausted = true;
            private boolean jmxEnabled = false;
        }

        @Data
        @NoArgsConstructor
        public static class ClusterConfig {

            private boolean validateClusterNodeMembership = true;
            private boolean closeStaleConnections = true;
            private Refresh refresh = new Refresh();

            @Data
            @NoArgsConstructor
            public static class Refresh {
                private boolean adaptive = true;
                private Duration period = Duration.ofSeconds(30);
                private boolean dynamicRefreshSources = true;
            }
        }

        @Data
        @NoArgsConstructor
        public static class ShareNativeConnection {
            private boolean standalone = true;
            private boolean cluster = false;
        }
    }

    @Data
    @NoArgsConstructor
    public static class Cache {

        private long defaultTtl = 18000;
        private String keyPrefix = "app";
        private boolean enableStatistics = true;
        private boolean cacheNullValues = false;
        private Ttl ttl = new Ttl();

        @Data
        @NoArgsConstructor
        public static class Ttl {
            private long ultraShort = 60;
            private long shortLived = 300;
            private long mediumLived = 1800;
            private long longLived = 3600;
            private long extraLongLived = 18000;
            private long daily = 86400;
            private long weekly = 604800;
            private long permanent = 0;
        }
    }

    @Data
    @NoArgsConstructor
    public static class TransactionSupport {
        private boolean standalone = true;
        private boolean cluster = false;
    }
}
