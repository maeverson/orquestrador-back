package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Representa uma execução (instância) de uma jornada
 * Mantém o estado de execução e histórico de uma jornada específica
 */
@Entity
@Table(name = "journey_instances", indexes = {
    @Index(name = "idx_journey_instance_status", columnList = "status"),
    @Index(name = "idx_journey_instance_correlation", columnList = "correlationId"),
    @Index(name = "idx_journey_instance_created", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JourneyInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    private Journey journey;

    /**
     * ID de correlação para rastreamento end-to-end
     */
    @Column(nullable = false, unique = true)
    private String correlationId;

    /**
     * ID de negócio (ex: CPF, número de conta, etc)
     */
    private String businessId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InstanceStatus status;

    /**
     * Step atual sendo executado
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_step_id")
    private Step currentStep;

    /**
     * Contexto de execução (variáveis compartilhadas entre steps)
     */
    @Column(columnDefinition = "TEXT")
    private String context;

    /**
     * Dados de entrada fornecidos ao iniciar a jornada
     */
    @Column(columnDefinition = "TEXT")
    private String input;

    /**
     * Resultado final da jornada
     */
    @Column(columnDefinition = "TEXT")
    private String output;

    /**
     * Informações de erro caso a jornada falhe
     */
    @Column(columnDefinition = "TEXT")
    private String errorDetails;

    /**
     * Código do erro
     */
    private String errorCode;

    @OneToMany(mappedBy = "journeyInstance", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startedAt ASC")
    private List<StepExecution> stepExecutions = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime failedAt;

    /**
     * Duração total em milissegundos
     */
    private Long durationMs;

    /**
     * Origem da requisição
     */
    private String source;

    /**
     * Tenant (multi-tenancy)
     */
    private String tenantId;

    /**
     * Usuário que iniciou
     */
    private String initiatedBy;

    /**
     * Metadados adicionais
     */
    @ElementCollection
    @CollectionTable(name = "journey_instance_metadata", 
                    joinColumns = @JoinColumn(name = "instance_id"))
    @MapKeyColumn(name = "key")
    @Column(name = "value")
    private Map<String, String> metadata = new HashMap<>();

    /**
     * Tentativas de retry
     */
    private Integer retryCount = 0;

    /**
     * Indica se é uma reexecução
     */
    private boolean isReplay = false;

    /**
     * ID da instância original (se for retry)
     */
    private UUID originalInstanceId;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = InstanceStatus.PENDING;
        }
    }

    public void markAsStarted() {
        this.status = InstanceStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
    }

    public void markAsCompleted(String output) {
        this.status = InstanceStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.output = output;
        calculateDuration();
    }

    public void markAsFailed(String errorCode, String errorDetails) {
        this.status = InstanceStatus.FAILED;
        this.failedAt = LocalDateTime.now();
        this.errorCode = errorCode;
        this.errorDetails = errorDetails;
        calculateDuration();
    }

    public void markAsCancelled() {
        this.status = InstanceStatus.CANCELLED;
        calculateDuration();
    }

    private void calculateDuration() {
        if (startedAt != null) {
            LocalDateTime endTime = completedAt != null ? completedAt : 
                                   (failedAt != null ? failedAt : LocalDateTime.now());
            this.durationMs = java.time.Duration.between(startedAt, endTime).toMillis();
        }
    }

    public enum InstanceStatus {
        PENDING,
        RUNNING,
        WAITING,
        COMPLETED,
        FAILED,
        CANCELLED,
        COMPENSATING
    }
}
