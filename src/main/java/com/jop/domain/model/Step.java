package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Representa um passo (step) dentro de uma jornada
 * Um step é uma unidade de trabalho executável
 */
@Entity
@Table(name = "steps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journey_id", nullable = false)
    private Journey journey;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StepType type;

    /**
     * Ordem de execução dentro da jornada
     */
    @Column(nullable = false)
    private Integer executionOrder;

    /**
     * Configuração específica do step (JSON)
     */
    @Column(columnDefinition = "TEXT")
    private String configuration;

    /**
     * ID do conector a ser usado (se aplicável)
     */
    private UUID connectorId;

    /**
     * Endpoint ou ação a ser executada
     */
    private String action;

    /**
     * Timeout em segundos
     */
    private Integer timeoutSeconds;

    /**
     * Número de retries
     */
    private Integer maxRetries;

    /**
     * Indica se o step é crítico (falha para a jornada)
     */
    private boolean critical = true;

    /**
     * Indica se pode ser executado em paralelo
     */
    private boolean parallel = false;

    /**
     * Step de compensação (Saga Pattern)
     */
    private UUID compensationStepId;

    /**
     * Condições para executar o step
     */
    @ElementCollection
    @CollectionTable(name = "step_conditions", joinColumns = @JoinColumn(name = "step_id"))
    @MapKeyColumn(name = "condition_key")
    @Column(name = "condition_value")
    private Map<String, String> conditions = new HashMap<>();

    /**
     * Mapeamento de entrada (transformação de dados)
     */
    @Column(columnDefinition = "TEXT")
    private String inputMapping;

    /**
     * Mapeamento de saída
     */
    @Column(columnDefinition = "TEXT")
    private String outputMapping;

    public enum StepType {
        /**
         * Chamada HTTP REST
         */
        HTTP_REST,
        
        /**
         * Publicação de evento
         */
        EVENT_PUBLISH,
        
        /**
         * Espera por evento externo
         */
        EVENT_WAIT,
        
        /**
         * Execução de regra de negócio
         */
        RULE_EXECUTION,
        
        /**
         * Decisão condicional
         */
        DECISION,
        
        /**
         * Execução paralela de substeps
         */
        PARALLEL_GATEWAY,
        
        /**
         * Aguardar conclusão de paralelos
         */
        JOIN_GATEWAY,
        
        /**
         * Submissão de tarefa manual
         */
        MANUAL_TASK,
        
        /**
         * Chamada SOAP
         */
        SOAP,
        
        /**
         * Publicação em fila
         */
        QUEUE_PUBLISH,
        
        /**
         * Execução de script
         */
        SCRIPT,
        
        /**
         * Webhook callback
         */
        WEBHOOK,
        
        /**
         * Step customizado
         */
        CUSTOM
    }
}
