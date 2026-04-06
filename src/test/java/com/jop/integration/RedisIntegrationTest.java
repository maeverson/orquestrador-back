package com.jop.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Integration tests for Redis caching and data storage
 * Uses TestContainers for Redis
 */
@SpringBootTest
@Testcontainers
@DisplayName("Redis Integration Tests")
class RedisIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(
        DockerImageName.parse("redis:7-alpine"))
        .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.redis.host", redis::getHost);
        registry.add("spring.redis.port", redis::getFirstMappedPort);
    }

    @Autowired
    private ReactiveRedisTemplate<String, Object> reactiveRedisTemplate;

    private String testKey;

    @BeforeEach
    void setUp() {
        testKey = "test:" + UUID.randomUUID();
    }

    @Test
    @DisplayName("Should store and retrieve journey instance from cache")
    void shouldStoreAndRetrieveJourneyInstance() {
        // Given
        String key = "journey:instance:" + UUID.randomUUID();
        Map<String, Object> instanceData = new HashMap<>();
        instanceData.put("journeyCode", "ONBOARDING");
        instanceData.put("status", "RUNNING");
        instanceData.put("correlationId", "corr-123");

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForValue()
                .set(key, instanceData)
                .then(reactiveRedisTemplate.opsForValue().get(key))
        )
        .expectNextMatches(data -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> retrieved = (Map<String, Object>) data;
            return "ONBOARDING".equals(retrieved.get("journeyCode")) &&
                   "RUNNING".equals(retrieved.get("status"));
        })
        .verifyComplete();
    }

    @Test
    @DisplayName("Should set expiration time for cached data")
    void shouldSetExpirationTimeForCachedData() {
        // Given
        String key = "temp:" + UUID.randomUUID();
        String value = "temporary data";
        Duration ttl = Duration.ofSeconds(5);

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForValue()
                .set(key, value, ttl)
                .then(reactiveRedisTemplate.expire(key, ttl))
        )
        .expectNext(Boolean.TRUE)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should increment counter atomically")
    void shouldIncrementCounterAtomically() {
        // Given
        String counterKey = "counter:" + UUID.randomUUID();

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForValue()
                .increment(counterKey)
                .then(reactiveRedisTemplate.opsForValue().increment(counterKey))
                .then(reactiveRedisTemplate.opsForValue().get(counterKey))
        )
        .expectNext(2L)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should store journey step results in hash")
    void shouldStoreJourneyStepResultsInHash() {
        // Given
        String hashKey = "journey:steps:" + UUID.randomUUID();
        Map<String, String> stepResults = new HashMap<>();
        stepResults.put("step1", "{\"status\":\"success\"}");
        stepResults.put("step2", "{\"status\":\"success\"}");
        stepResults.put("step3", "{\"status\":\"pending\"}");

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForHash()
                .putAll(hashKey, stepResults)
                .then(reactiveRedisTemplate.opsForHash().get(hashKey, "step1"))
        )
        .expectNext("{\"status\":\"success\"}")
        .verifyComplete();
    }

    @Test
    @DisplayName("Should get all fields from hash")
    void shouldGetAllFieldsFromHash() {
        // Given
        String hashKey = "config:" + UUID.randomUUID();
        Map<String, String> config = new HashMap<>();
        config.put("timeout", "30");
        config.put("retries", "3");
        config.put("enabled", "true");

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForHash()
                .putAll(hashKey, config)
                .then(reactiveRedisTemplate.opsForHash().size(hashKey))
        )
        .expectNext(3L)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should delete key from cache")
    void shouldDeleteKeyFromCache() {
        // Given
        String key = "delete:" + UUID.randomUUID();
        String value = "to be deleted";

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForValue()
                .set(key, value)
                .then(reactiveRedisTemplate.delete(key))
                .then(reactiveRedisTemplate.hasKey(key))
        )
        .expectNext(Boolean.FALSE)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should check if key exists")
    void shouldCheckIfKeyExists() {
        // Given
        String key = "exists:" + UUID.randomUUID();

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.hasKey(key)
                .then(reactiveRedisTemplate.opsForValue().set(key, "value"))
                .then(reactiveRedisTemplate.hasKey(key))
        )
        .expectNext(Boolean.TRUE)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should add items to set")
    void shouldAddItemsToSet() {
        // Given
        String setKey = "tags:" + UUID.randomUUID();

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.opsForSet()
                .add(setKey, "tag1", "tag2", "tag3")
                .then(reactiveRedisTemplate.opsForSet().size(setKey))
        )
        .expectNext(3L)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should publish message to channel")
    void shouldPublishMessageToChannel() {
        // Given
        String channel = "events";
        String message = "{\"eventType\":\"JOURNEY_COMPLETED\"}";

        // When & Then
        StepVerifier.create(
            reactiveRedisTemplate.convertAndSend(channel, message)
        )
        .expectNextCount(1)
        .verifyComplete();
    }

    @Test
    @DisplayName("Should validate Redis template is configured")
    void shouldValidateRedisTemplateIsConfigured() {
        org.junit.jupiter.api.Assertions.assertNotNull(reactiveRedisTemplate);
    }
}
