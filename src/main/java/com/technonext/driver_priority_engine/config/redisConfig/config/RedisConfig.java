package com.technonext.driver_priority_engine.config.redisConfig.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.ReadFrom;
import io.lettuce.core.SocketOptions;
import io.lettuce.core.TimeoutOptions;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import jakarta.annotation.PreDestroy;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


@Configuration
@EnableCaching
public class RedisConfig implements CachingConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(RedisConfig.class);

    private final RedisProperties redisProperties;
    private LettuceConnectionFactory connectionFactory;

    public RedisConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    @Bean
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "standalone", matchIfMissing = true)
    public RedisStandaloneConfiguration redisStandaloneConfiguration() {
        logger.info("Initializing Redis STANDALONE Configuration");
        logger.info("Host: {}, Port: {}, Database: {}",
                redisProperties.getHost(), redisProperties.getPort(), redisProperties.getDatabase());

        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisProperties.getHost());
        config.setPort(redisProperties.getPort());
        config.setDatabase(redisProperties.getDatabase());

        if (redisProperties.getPassword() != null && !redisProperties.getPassword().isEmpty()) {
            config.setPassword(redisProperties.getPassword());
            logger.debug("Redis password configured");
        }

        logger.info("Redis Standalone configuration completed");
        return config;
    }

    /// Redis Cluster Configuration Bean.
    /// Active only when mode=cluster.
    @Bean
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "cluster")
    public RedisClusterConfiguration redisClusterConfiguration() {
        logger.info("Initializing Redis CLUSTER Configuration");
        logger.info("Cluster nodes: {}", redisProperties.getCluster().getNodes());

        String clusterNodes = redisProperties.getCluster().getNodes();
        if (clusterNodes == null || clusterNodes.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Redis cluster nodes must be configured when mode=cluster. " +
                            "Set spring.data.redis.cluster.nodes property."
            );
        }

        RedisClusterConfiguration clusterConfig = new RedisClusterConfiguration();
        /// Parse and add cluster nodes
        Arrays.stream(clusterNodes.split(","))
                .map(String::trim)
                .filter(node -> !node.isEmpty())
                .forEach(node -> {
                    try {
                        String[] parts = node.split(":");
                        if (parts.length != 2) {
                            logger.error("Invalid node format: {}. Expected format: host:port", node);
                            throw new IllegalArgumentException("Invalid node format: " + node);
                        }
                        String nodeHost = parts[0].trim();
                        int nodePort = Integer.parseInt(parts[1].trim());
                        clusterConfig.clusterNode(nodeHost, nodePort);
                        logger.debug("Added cluster node: {}:{}", nodeHost, nodePort);
                    } catch (NumberFormatException e) {
                        logger.error("Invalid port number in node: {}", node, e);
                        throw new IllegalArgumentException("Invalid port number in node: " + node, e);
                    }
                });

        if (redisProperties.getPassword() != null && !redisProperties.getPassword().isEmpty()) {
            clusterConfig.setPassword(redisProperties.getPassword());
            logger.debug("Redis cluster password configured");
        }

        clusterConfig.setMaxRedirects(redisProperties.getCluster().getMaxRedirects());
        logger.info("Max redirects set to: {}", redisProperties.getCluster().getMaxRedirects());
        logger.info("Redis Cluster configuration completed");

        return clusterConfig;
    }

    @Bean
    public RedisCommandEventLogger redisCommandEventLogger() {
        return new RedisCommandEventLogger(redisProperties);
    }

    /// Client Resources for Lettuce
    /// Shared across all connections for efficiency
    @Bean(destroyMethod = "shutdown")
    public ClientResources clientResources(RedisCommandEventLogger eventLogger) {
        logger.info("Configuring client resources with IO threads: {}, Computation threads: {}",
                redisProperties.getLettuce().getIoThreadPoolSize(),
                redisProperties.getLettuce().getComputationThreadPoolSize());

        DefaultClientResources resources = DefaultClientResources.builder()
                .ioThreadPoolSize(redisProperties.getLettuce().getIoThreadPoolSize())
                .computationThreadPoolSize(redisProperties.getLettuce().getComputationThreadPoolSize())
                .build();
        resources.eventBus().get().subscribe(eventLogger);
        return resources;
    }

    /// Generic Object Pool Configuration.
    /// Used for connection pooling in both modes.
    @Bean
    public GenericObjectPoolConfig<Object> redisPoolConfig() {
        RedisProperties.Lettuce.Pool poolProps = redisProperties.getLettuce().getPool();

        GenericObjectPoolConfig<Object> config = new GenericObjectPoolConfig<>();
        config.setMaxTotal(poolProps.getMaxActive());
        config.setMaxIdle(poolProps.getMaxIdle());
        config.setMinIdle(poolProps.getMinIdle());
        config.setMaxWait(poolProps.getMaxWait());
        config.setTestOnBorrow(poolProps.isTestOnBorrow());
        config.setTestOnReturn(poolProps.isTestOnReturn());
        config.setTestWhileIdle(poolProps.isTestWhileIdle());
        config.setMinEvictableIdleTime(poolProps.getMinEvictableIdleTime());
        config.setTimeBetweenEvictionRuns(poolProps.getTimeBetweenEvictionRuns());
        config.setNumTestsPerEvictionRun(poolProps.getNumTestsPerEvictionRun());
        config.setBlockWhenExhausted(poolProps.isBlockWhenExhausted());
        config.setJmxEnabled(poolProps.isJmxEnabled());

        logger.debug("Redis pool configuration: maxTotal={}, maxIdle={}, minIdle={}, testOnBorrow={}, testWhileIdle={}",
                poolProps.getMaxActive(), poolProps.getMaxIdle(), poolProps.getMinIdle(),
                poolProps.isTestOnBorrow(), poolProps.isTestWhileIdle());
        return config;
    }

    /// Lettuce Client Configuration for STANDALONE mode
    @Bean
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "standalone", matchIfMissing = true)
    public LettuceClientConfiguration standaloneLettuceClientConfiguration(
            GenericObjectPoolConfig poolConfig, ClientResources clientResources) {

        logger.info("Configuring Lettuce client for STANDALONE mode");

        SocketOptions socketOptions = SocketOptions.builder()
                .connectTimeout(redisProperties.getConnectTimeout())
                .keepAlive(redisProperties.getLettuce().getSocket().isKeepAlive())
                .tcpNoDelay(redisProperties.getLettuce().getSocket().isTcpNoDelay())
                .build();

        ClientOptions clientOptions = ClientOptions.builder()
                .socketOptions(socketOptions)
                .autoReconnect(redisProperties.getLettuce().isAutoReconnect())
                .pingBeforeActivateConnection(redisProperties.getLettuce().isPingBeforeActivateConnection())
                .timeoutOptions(TimeoutOptions.enabled(redisProperties.getTimeout()))
                .build();

        LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder builder =
                LettucePoolingClientConfiguration.builder();

        builder.poolConfig(poolConfig)
                .clientResources(clientResources)
                .clientOptions(clientOptions)
                .commandTimeout(redisProperties.getTimeout())
                .shutdownTimeout(redisProperties.getLettuce().getShutdownTimeout());

        logger.info("Lettuce STANDALONE client configuration completed");
        return builder.build();
    }

    /// Lettuce Client Configuration for CLUSTER mode
    @Bean
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "cluster")
    public LettuceClientConfiguration clusterLettuceClientConfiguration(
            GenericObjectPoolConfig poolConfig, ClientResources clientResources) {

        logger.info("Configuring Lettuce client for CLUSTER mode with pooling");

        RedisProperties.Lettuce.ClusterConfig clusterProps = redisProperties.getLettuce().getCluster();

        SocketOptions socketOptions = SocketOptions.builder()
                .connectTimeout(redisProperties.getConnectTimeout())
                .keepAlive(redisProperties.getLettuce().getSocket().isKeepAlive())
                .tcpNoDelay(redisProperties.getLettuce().getSocket().isTcpNoDelay())
                .build();

        ClusterTopologyRefreshOptions.Builder topologyRefreshBuilder = ClusterTopologyRefreshOptions.builder()
                .enablePeriodicRefresh(clusterProps.getRefresh().getPeriod())
                .dynamicRefreshSources(clusterProps.getRefresh().isDynamicRefreshSources())
                .closeStaleConnections(clusterProps.isCloseStaleConnections());

        if (clusterProps.getRefresh().isAdaptive()) {
            topologyRefreshBuilder.enableAllAdaptiveRefreshTriggers();
        }

        ClusterTopologyRefreshOptions topologyRefreshOptions = topologyRefreshBuilder.build();

        ClusterClientOptions clientOptions = ClusterClientOptions.builder()
                .socketOptions(socketOptions)
                .autoReconnect(redisProperties.getLettuce().isAutoReconnect())
                .pingBeforeActivateConnection(redisProperties.getLettuce().isPingBeforeActivateConnection())
                .validateClusterNodeMembership(clusterProps.isValidateClusterNodeMembership())
                .topologyRefreshOptions(topologyRefreshOptions)
                .timeoutOptions(TimeoutOptions.enabled(redisProperties.getTimeout()))
                .maxRedirects(redisProperties.getCluster().getMaxRedirects())
                .build();

        LettucePoolingClientConfiguration.LettucePoolingClientConfigurationBuilder builder =
                LettucePoolingClientConfiguration.builder();

        builder.poolConfig(poolConfig)
                .clientResources(clientResources)
                .clientOptions(clientOptions)
                .commandTimeout(redisProperties.getTimeout())
                .shutdownTimeout(redisProperties.getLettuce().getShutdownTimeout())
                .readFrom(ReadFrom.REPLICA_PREFERRED);

        logger.info("Lettuce CLUSTER client configuration completed");
        return builder.build();
    }

    /// Redis Connection Factory for STANDALONE mode
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "standalone", matchIfMissing = true)
    public LettuceConnectionFactory standaloneRedisConnectionFactory(
            RedisStandaloneConfiguration standaloneConfig, LettuceClientConfiguration standaloneLettuceClientConfiguration) {

        logger.info("Creating Lettuce Connection Factory for STANDALONE mode");
        LettuceConnectionFactory factory = new LettuceConnectionFactory(standaloneConfig, standaloneLettuceClientConfiguration);

        factory.setShareNativeConnection(redisProperties.getLettuce().getShareNativeConnection().isStandalone());
        factory.setValidateConnection(redisProperties.getLettuce().isValidateConnection());
        factory.afterPropertiesSet();

        this.connectionFactory = factory;

        logger.info("Redis STANDALONE connection factory created successfully (shareNativeConnection: {})",
                redisProperties.getLettuce().getShareNativeConnection().isStandalone());
        return factory;
    }

    /// Redis Connection Factory for CLUSTER mode
    @Bean
    @Primary
    @ConditionalOnProperty(name = "spring.data.redis.mode", havingValue = "cluster")
    public LettuceConnectionFactory clusterRedisConnectionFactory(
            RedisClusterConfiguration clusterConfig,
            LettuceClientConfiguration clusterLettuceClientConfiguration) {

        logger.info("Creating Lettuce Connection Factory for CLUSTER mode");
        LettuceConnectionFactory factory = new LettuceConnectionFactory(
                clusterConfig, clusterLettuceClientConfiguration);

        factory.setShareNativeConnection(redisProperties.getLettuce()
                .getShareNativeConnection().isCluster());
        factory.setValidateConnection(redisProperties.getLettuce().isValidateConnection());
        factory.afterPropertiesSet();
        try {
            factory.getConnection().close();
            logger.info("Initial cluster topology refresh completed");
        } catch (Exception e) {
            logger.warn("Could not perform initial topology refresh: {}", e.getMessage());
        }
        this.connectionFactory = factory;
        logger.info("Redis CLUSTER connection factory created successfully");
        return factory;
    }

    /// Custom ObjectMapper for Redis serialization.
    @Bean(name = "redisObjectMapper")
    public ObjectMapper redisObjectMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
                .build();
    }

    /// Primary RedisTemplate with Object values.
    @Primary
    @Bean(name = "redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        logger.info("Creating primary RedisTemplate for {} mode", redisProperties.getMode().toUpperCase());

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        boolean enableTransactionSupport = "cluster".equalsIgnoreCase(redisProperties.getMode())
                ? redisProperties.getEnableTransactionSupport().isCluster()
                : redisProperties.getEnableTransactionSupport().isStandalone();

        template.setEnableTransactionSupport(enableTransactionSupport);
        template.setEnableDefaultSerializer(false);
        template.afterPropertiesSet();

        logger.info("Primary RedisTemplate created for {} mode (transactionSupport: {})",
                redisProperties.getMode().toUpperCase(), enableTransactionSupport);
        return template;
    }

    /// StringRedisTemplate for simple string operations
    @Bean(name = "stringRedisTemplate")
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        logger.info("Creating StringRedisTemplate");
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);

        boolean enableTransactionSupport = "cluster".equalsIgnoreCase(redisProperties.getMode())
                ? redisProperties.getEnableTransactionSupport().isCluster()
                : redisProperties.getEnableTransactionSupport().isStandalone();

        template.setEnableTransactionSupport(enableTransactionSupport);
        template.afterPropertiesSet();
        return template;
    }

    /// Cache Manager with multiple cache configurations
    @Bean
    @Primary
    @Override
    public CacheManager cacheManager() {
        logger.info("Creating RedisCacheManager with multiple cache configurations for {} mode",
                redisProperties.getMode().toUpperCase());

        RedisProperties.Cache.Ttl ttlProps = redisProperties.getCache().getTtl();
        RedisCacheConfiguration defaultConfig = createCacheConfiguration(redisProperties.getCache().getDefaultTtl());

        /// Cache-specific configurations
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        /// Ultra short-lived cache
        cacheConfigurations.put("ultraShort", createCacheConfiguration(ttlProps.getUltraShort()));

        /// Short-lived cache
        cacheConfigurations.put("shortLived", createCacheConfiguration(ttlProps.getShortLived()));

        /// Medium-lived cache
        cacheConfigurations.put("mediumLived", createCacheConfiguration(ttlProps.getMediumLived()));

        /// Long-lived cache
        cacheConfigurations.put("longLived", createCacheConfiguration(ttlProps.getLongLived()));

        /// Extra long-lived cache
        cacheConfigurations.put("extraLongLived", createCacheConfiguration(ttlProps.getExtraLongLived()));

        /// Daily cache
        cacheConfigurations.put("daily", createCacheConfiguration(ttlProps.getDaily()));

        /// Weekly cache
        cacheConfigurations.put("weekly", createCacheConfiguration(ttlProps.getWeekly()));

        /// Permanent cache (no expiration)
        cacheConfigurations.put("permanent",
                createCacheConfiguration(Duration.ZERO).entryTtl(Duration.ZERO));

        logger.info("Configured {} named cache configurations with TTLs - ultraShort: {}s, shortLived: {}s, mediumLived: {}s, longLived: {}s, daily: {}s, weekly: {}s",
                cacheConfigurations.size(), ttlProps.getUltraShort(), ttlProps.getShortLived(),
                ttlProps.getMediumLived(), ttlProps.getLongLived(), ttlProps.getDaily(), ttlProps.getWeekly());

        RedisCacheManager.RedisCacheManagerBuilder builder = RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations);

        if ("standalone".equalsIgnoreCase(redisProperties.getMode())) {
            builder.transactionAware();
        }

        if (redisProperties.getCache().isEnableStatistics()) {
            builder.enableStatistics();
            logger.info("Cache statistics enabled");
        }
        return builder.build();
    }

    /// Create cache configuration with TTL in seconds
    private RedisCacheConfiguration createCacheConfiguration(long ttlSeconds) {
        return createCacheConfiguration(Duration.ofSeconds(ttlSeconds));
    }

    /// Create cache configuration with Duration
    private RedisCacheConfiguration createCacheConfiguration(Duration ttl) {
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        RedisSerializer<?> jsonSerializer = RedisSerializer.json();
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith(redisProperties.getCache().getKeyPrefix() + ":")
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(stringSerializer))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));

        if (!redisProperties.getCache().isCacheNullValues()) config = config.disableCachingNullValues();
        if (!ttl.isZero()) config = config.entryTtl(ttl);
        return config;
    }

    /// Custom Key Generator.
    /// Generates cache keys based on class, method, and parameters
    @Bean
    @Override
    public KeyGenerator keyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(target.getClass().getSimpleName()).append(":");
            sb.append(method.getName()).append(":");

            if (params.length > 0) {
                sb.append(Arrays.stream(params)
                        .map(obj -> obj != null ? obj.toString() : "null")
                        .collect(Collectors.joining(",")));
            }
            return sb.toString();
        };
    }

    /// Custom Cache Error Handler.
    /// Prevents cache failures from breaking application flow
    @Bean
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
                logger.error("Cache GET error - Cache: {}, Key: {}, Mode: {}",
                        cache.getName(), key, redisProperties.getMode(), exception);
            }

            @Override
            public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
                logger.error("Cache PUT error - Cache: {}, Key: {}, Mode: {}",
                        cache.getName(), key, redisProperties.getMode(), exception);
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
                logger.error("Cache EVICT error - Cache: {}, Key: {}, Mode: {}",
                        cache.getName(), key, redisProperties.getMode(), exception);
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {
                logger.error("Cache CLEAR error - Cache: {}, Mode: {}",
                        cache.getName(), redisProperties.getMode(), exception);
            }
        };
    }

    /// Cleanup method for graceful shutdown.
    @PreDestroy
    public void cleanup() {
        logger.info("Shutting down Redis connections (mode: {})", redisProperties.getMode().toUpperCase());
        if (connectionFactory != null) {
            try {
                connectionFactory.destroy();
                logger.info("Redis connections closed successfully");
            } catch (Exception e) {
                logger.error("Error closing Redis connections", e);
            }
        }
    }
}