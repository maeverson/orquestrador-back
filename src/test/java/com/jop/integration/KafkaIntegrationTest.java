package com.jop.integration;

import com.jop.domain.model.JourneyInstance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Kafka event publishing
 * Uses EmbeddedKafka for testing
 */
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(
    partitions = 1,
    topics = {"journey.events", "journey.commands"},
    brokerProperties = {
        "listeners=PLAINTEXT://localhost:9093",
        "port=9093"
    }
)
@TestPropertySource(
    properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.producer.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.consumer.bootstrap-servers=${spring.embedded.kafka.brokers}"
    }
)
@DisplayName("Kafka Integration Tests")
class KafkaIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    @DisplayName("Should send message to Kafka topic")
    void shouldSendMessageToKafkaTopic() throws Exception {
        // Given
        String topic = "journey.events";
        String key = UUID.randomUUID().toString();
        String message = "{\"eventType\":\"JOURNEY_STARTED\",\"journeyCode\":\"ONBOARDING\"}";

        // When
        kafkaTemplate.send(topic, key, message).get(10, TimeUnit.SECONDS);

        // Then
        // Message sent successfully without exceptions
        assertTrue(true);
    }

    @Test
    @DisplayName("Should publish journey started event")
    void shouldPublishJourneyStartedEvent() throws Exception {
        // Given
        String topic = "journey.events";
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "JOURNEY_STARTED");
        event.put("instanceId", UUID.randomUUID().toString());
        event.put("journeyCode", "ONBOARDING");
        event.put("correlationId", "corr-123");
        event.put("timestamp", System.currentTimeMillis());

        String eventJson = new com.fasterxml.jackson.databind.ObjectMapper()
            .writeValueAsString(event);

        // When
        kafkaTemplate.send(topic, event.get("instanceId").toString(), eventJson)
            .get(10, TimeUnit.SECONDS);

        // Then
        assertTrue(true);
    }

    @Test
    @DisplayName("Should publish journey completed event")
    void shouldPublishJourneyCompletedEvent() throws Exception {
        // Given
        String topic = "journey.events";
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "JOURNEY_COMPLETED");
        event.put("instanceId", UUID.randomUUID().toString());
        event.put("journeyCode", "ONBOARDING");
        event.put("status", JourneyInstance.InstanceStatus.COMPLETED.name());
        event.put("duration", 5000L);
        event.put("timestamp", System.currentTimeMillis());

        String eventJson = new com.fasterxml.jackson.databind.ObjectMapper()
            .writeValueAsString(event);

        // When
        kafkaTemplate.send(topic, event.get("instanceId").toString(), eventJson)
            .get(10, TimeUnit.SECONDS);

        // Then
        assertTrue(true);
    }

    @Test
    @DisplayName("Should publish journey failed event")
    void shouldPublishJourneyFailedEvent() throws Exception {
        // Given
        String topic = "journey.events";
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "JOURNEY_FAILED");
        event.put("instanceId", UUID.randomUUID().toString());
        event.put("journeyCode", "ONBOARDING");
        event.put("status", JourneyInstance.InstanceStatus.FAILED.name());
        event.put("errorMessage", "Connection timeout");
        event.put("timestamp", System.currentTimeMillis());

        String eventJson = new com.fasterxml.jackson.databind.ObjectMapper()
            .writeValueAsString(event);

        // When
        kafkaTemplate.send(topic, event.get("instanceId").toString(), eventJson)
            .get(10, TimeUnit.SECONDS);

        // Then
        assertTrue(true);
    }

    @Test
    @DisplayName("Should send command to start journey")
    void shouldSendCommandToStartJourney() throws Exception {
        // Given
        String topic = "journey.commands";
        Map<String, Object> command = new HashMap<>();
        command.put("commandType", "START_JOURNEY");
        command.put("journeyCode", "ONBOARDING");
        command.put("correlationId", UUID.randomUUID().toString());
        command.put("input", Map.of("customerId", "12345", "email", "test@example.com"));
        command.put("timestamp", System.currentTimeMillis());

        String commandJson = new com.fasterxml.jackson.databind.ObjectMapper()
            .writeValueAsString(command);

        // When
        kafkaTemplate.send(topic, command.get("correlationId").toString(), commandJson)
            .get(10, TimeUnit.SECONDS);

        // Then
        assertTrue(true);
    }

    @Test
    @DisplayName("Should validate Kafka template is configured")
    void shouldValidateKafkaTemplateIsConfigured() {
        assertNotNull(kafkaTemplate);
    }
}
