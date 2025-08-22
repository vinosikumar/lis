package com.registration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Configuration class for setting up Redis with Spring Boot.
 * It configures Redis connection factory and Redis template with custom serializers.
 */
@Configuration
public class RedisConfig {

    /**
     * Creates a RedisConnectionFactory using Lettuce client with the provided host and port.
     *
     * @param host the Redis server hostname
     * @param port the Redis server port
     * @return a LettuceConnectionFactory configured with the provided host and port
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory(
            @Value("${spring.redis.host}") String host,
            @Value("${spring.redis.port}") int port) {
        LettuceConnectionFactory factory = new LettuceConnectionFactory(host, port);
        return factory;
    }

    /**
     * Creates and configures a RedisTemplate with custom serializers.
     * Keys and hash keys are serialized as plain strings.
     * Values and hash values are serialized as JSON using Jackson without type metadata.
     *
     * @param factory the RedisConnectionFactory used to establish connections
     * @return a RedisTemplate configured with custom serialization
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Create a clean Jackson ObjectMapper without type metadata
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL); // ignore nulls
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false); // safe for empty values

        // Jackson JSON serializer with no extra type info
        Jackson2JsonRedisSerializer<Object> jsonSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
        jsonSerializer.setObjectMapper(mapper);

        // Key and hash key as plain strings
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());

        // Value and hash value as JSON (no type metadata)
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }
}