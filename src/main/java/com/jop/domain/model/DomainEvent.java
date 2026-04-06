package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa um evento de domínio publicado pela plataforma
 * Suporta Event Sourcing e Event-Driven Architecture
 */
@Entity
@Table(name = "domain_events", indexes = {
    @Index(name = "idx_event_type", columnList = "eventType"),
    @Index(name = "idx_event_timestamp", columnList = "timestamp"),
    @Index(name = "idx_event_aggregate", columnList = "aggregateId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomainEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String eventType;

    /**
     * ID da agregação (Journey Instance, Step Execution, etc)
     */
    @Column(nullable = false)
    private UUID aggregateId;

    /**
     * Tipo da agregação
     */
    @Column(nullable = false)
    private String aggregateType;

    /**
     * Correlation ID para rastreamento
     */
    @Column(nullable = false)
    private String correlationId;

    /**
     * Payload do evento (JSON)
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String payload;

    /**
     * Metadados adicionais
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    /**
     * Versão do evento (para versionamento de schema)
     */
    private String version;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    /**
     * Origem do evento
     */
    private String source;

    /**
     * Usuário que gerou o evento
     */
    private String userId;

    /**
     * Tenant
     */
    private String tenantId;

    /**
     * Indica se foi publicado no sistema de mensageria
     */
    private boolean published = false;

    /**
     * Timestamp de publicação
     */
    private LocalDateTime publishedAt;

    /**
     * Número de tentativas de publicação
     */
    private Integer publishAttempts = 0;

    /**
     * Último erro de publicação
     */
    @Column(columnDefinition = "TEXT")
    private String publishError;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }

    public void markAsPublished() {
        this.published = true;
        this.publishedAt = LocalDateTime.now();
    }

    public void incrementPublishAttempts(String error) {
        this.publishAttempts++;
        this.publishError = error;
    }
}
