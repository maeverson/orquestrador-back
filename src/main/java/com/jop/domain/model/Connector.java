package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Representa um conector de integração (iPaaS-like)
 * Conectores podem ser REST, Kafka, SOAP, Webhooks, etc
 */
@Entity
@Table(name = "connectors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Connector {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConnectorType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConnectorStatus status;

    /**
     * URL base ou endpoint principal
     */
    private String baseUrl;

    /**
     * Configurações específicas do conector
     */
    @Column(columnDefinition = "TEXT")
    private String configuration;

    /**
     * Credenciais (criptografadas)
     */
    @Column(columnDefinition = "TEXT")
    private String credentials;

    /**
     * Headers padrão
     */
    @ElementCollection
    @CollectionTable(name = "connector_headers", joinColumns = @JoinColumn(name = "connector_id"))
    @MapKeyColumn(name = "header_name")
    @Column(name = "header_value")
    private Map<String, String> defaultHeaders = new HashMap<>();

    /**
     * Timeout padrão em segundos
     */
    private Integer defaultTimeoutSeconds;

    /**
     * Retry settings
     */
    private Integer maxRetries;
    private Integer retryBackoffMs;

    /**
     * Rate limiting
     */
    private Integer maxRequestsPerSecond;

    /**
     * Circuit breaker settings
     */
    private boolean circuitBreakerEnabled = true;
    private Integer failureThreshold;
    private Integer recoveryTimeSeconds;

    /**
     * Versão do conector
     */
    private String version;

    /**
     * Tenant (multi-tenancy)
     */
    private String tenantId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;

    /**
     * Indica se está ativo
     */
    private boolean active = true;

    /**
     * Health check endpoint
     */
    private String healthCheckUrl;

    /**
     * Última verificação de saúde
     */
    private LocalDateTime lastHealthCheck;

    /**
     * Status da última verificação
     */
    private boolean healthy = true;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ConnectorType {
        HTTP_REST,
        SOAP,
        KAFKA,
        RABBITMQ,
        SQS,
        SNS,
        WEBHOOK,
        GRPC,
        GRAPHQL,
        DATABASE,
        SFTP,
        S3,
        CUSTOM
    }

    public enum ConnectorStatus {
        ACTIVE,
        INACTIVE,
        MAINTENANCE,
        DEPRECATED,
        ERROR
    }
}
