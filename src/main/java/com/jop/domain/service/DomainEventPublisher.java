package com.jop.domain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.event.JourneyEvents;
import com.jop.domain.model.DomainEvent;
import com.jop.domain.repository.DomainEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Serviço responsável por publicar eventos de domínio
 * Implementa Event Sourcing pattern
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final DomainEventRepository eventRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ObjectMapper objectMapper;

    @Transactional
    public void publishJourneyStarted(JourneyEvents.JourneyStarted event) {
        publishAndStore(
            "journey.started",
            event.getJourneyInstanceId(),
            "JourneyInstance",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void publishJourneyCompleted(JourneyEvents.JourneyCompleted event) {
        publishAndStore(
            "journey.completed",
            event.getJourneyInstanceId(),
            "JourneyInstance",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void publishJourneyFailed(JourneyEvents.JourneyFailed event) {
        publishAndStore(
            "journey.failed",
            event.getJourneyInstanceId(),
            "JourneyInstance",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void publishStepStarted(JourneyEvents.StepStarted event) {
        publishAndStore(
            "journey.step.started",
            event.getStepExecutionId(),
            "StepExecution",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void publishStepCompleted(JourneyEvents.StepCompleted event) {
        publishAndStore(
            "journey.step.completed",
            event.getStepExecutionId(),
            "StepExecution",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    @Transactional
    public void publishStepFailed(JourneyEvents.StepFailed event) {
        publishAndStore(
            "journey.step.failed",
            event.getStepExecutionId(),
            "StepExecution",
            event.getCorrelationId(),
            event
        );
        applicationEventPublisher.publishEvent(event);
    }

    private void publishAndStore(String eventType, UUID aggregateId, String aggregateType, 
                                 String correlationId, Object payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);
            
            DomainEvent domainEvent = DomainEvent.builder()
                .eventType(eventType)
                .aggregateId(aggregateId)
                .aggregateType(aggregateType)
                .correlationId(correlationId)
                .payload(payloadJson)
                .version("1.0")
                .source("jop-platform")
                .timestamp(LocalDateTime.now())
                .published(false)
                .build();
            
            eventRepository.save(domainEvent);
            log.info("Domain event stored: type={}, aggregateId={}, correlationId={}", 
                    eventType, aggregateId, correlationId);
            
        } catch (JsonProcessingException e) {
            log.error("Error serializing event payload", e);
            throw new RuntimeException("Failed to store domain event", e);
        }
    }
}
