package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa a execução de um step específico dentro de uma instância de jornada
 * Mantém histórico e estado de cada execução
 */
@Entity
@Table(name = "step_executions", indexes = {
    @Index(name = "idx_step_execution_status", columnList = "status"),
    @Index(name = "idx_step_execution_started", columnList = "startedAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StepExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_instance_id", nullable = false)
    private JourneyInstance journeyInstance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "step_id", nullable = false)
    private Step step;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExecutionStatus status;

    /**
     * Dados de entrada processados
     */
    @Column(columnDefinition = "TEXT")
    private String input;

    /**
     * Dados de saída produzidos
     */
    @Column(columnDefinition = "TEXT")
    private String output;

    /**
     * Detalhes de erro (se houver)
     */
    @Column(columnDefinition = "TEXT")
    private String errorDetails;

    /**
     * Código do erro
     */
    private String errorCode;

    /**
     * Stack trace (para debugging)
     */
    @Column(columnDefinition = "TEXT")
    private String stackTrace;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime failedAt;

    /**
     * Duração em milissegundos
     */
    private Long durationMs;

    /**
     * Número da tentativa (retry)
     */
    private Integer attemptNumber = 1;

    /**
     * Indica se foi bem sucedido após retry
     */
    private boolean retriedSuccessfully = false;

    /**
     * Trace ID para correlação distribuída
     */
    private String traceId;

    /**
     * Span ID para correlação distribuída
     */
    private String spanId;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = ExecutionStatus.PENDING;
        }
    }

    public void markAsStarted() {
        this.status = ExecutionStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
    }

    public void markAsCompleted(String output) {
        this.status = ExecutionStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.output = output;
        calculateDuration();
    }

    public void markAsFailed(String errorCode, String errorDetails) {
        this.status = ExecutionStatus.FAILED;
        this.failedAt = LocalDateTime.now();
        this.errorCode = errorCode;
        this.errorDetails = errorDetails;
        calculateDuration();
    }

    public void markAsSkipped() {
        this.status = ExecutionStatus.SKIPPED;
        calculateDuration();
    }

    private void calculateDuration() {
        if (startedAt != null) {
            LocalDateTime endTime = completedAt != null ? completedAt : 
                                   (failedAt != null ? failedAt : LocalDateTime.now());
            this.durationMs = java.time.Duration.between(startedAt, endTime).toMillis();
        }
    }

    public enum ExecutionStatus {
        PENDING,
        RUNNING,
        COMPLETED,
        FAILED,
        SKIPPED,
        COMPENSATED,
        RETRYING
    }
}
