package com.jop.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.event.JourneyEvents;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Publisher de eventos para Kafka
 * Responsável por publicar eventos de domínio no Kafka
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String JOURNEY_EVENTS_TOPIC = "journey-events";

    public void publishJourneyStarted(JourneyEvents.JourneyStarted event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.started");
    }

    public void publishJourneyCompleted(JourneyEvents.JourneyCompleted event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.completed");
    }

    public void publishJourneyFailed(JourneyEvents.JourneyFailed event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.failed");
    }

    public void publishStepStarted(JourneyEvents.StepStarted event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.step.started");
    }

    public void publishStepCompleted(JourneyEvents.StepCompleted event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.step.completed");
    }

    public void publishStepFailed(JourneyEvents.StepFailed event) {
        publishEvent(JOURNEY_EVENTS_TOPIC, event.getCorrelationId(), event, "journey.step.failed");
    }

    private void publishEvent(String topic, String key, Object event, String eventType) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Event published successfully: type={}, key={}, partition={}, offset={}", 
                            eventType, key, 
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to publish event: type={}, key={}", eventType, key, ex);
                }
            });
            
        } catch (Exception e) {
            log.error("Error serializing event: type={}", eventType, e);
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
