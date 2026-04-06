package com.jop.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.DomainEvent;
import com.jop.domain.repository.DomainEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Consumer de eventos Kafka
 * Pode ser usado para processar eventos externos ou reagir a eventos internos
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaEventConsumer {

    private final DomainEventRepository eventRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "journey-events", groupId = "jop-platform")
    public void consumeJourneyEvent(String message) {
        try {
            log.info("Consuming event from Kafka: {}", message);
            
            // Processar evento
            // Aqui você pode adicionar lógica específica de processamento
            
        } catch (Exception e) {
            log.error("Error consuming event", e);
        }
    }

    @KafkaListener(topics = "external-events", groupId = "jop-platform")
    public void consumeExternalEvent(String message) {
        try {
            log.info("Consuming external event: {}", message);
            
            // Processar eventos externos que podem iniciar ou avançar jornadas
            
        } catch (Exception e) {
            log.error("Error consuming external event", e);
        }
    }
}
