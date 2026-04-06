package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Representa uma regra de negócio cross-domínio
 * Regras podem ser usadas em decisões dentro de jornadas
 */
@Entity
@Table(name = "rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rule {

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
    private RuleType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleStatus status;

    /**
     * Definição da regra (pode ser expressão, script, ou DSL)
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String definition;

    /**
     * Linguagem da regra (SPEL, JavaScript, Groovy, JSON, etc)
     */
    @Column(nullable = false)
    private String language;

    /**
     * Versão da regra
     */
    private String version;

    /**
     * Prioridade de execução
     */
    private Integer priority = 0;

    /**
     * Domínios envolvidos
     */
    @ElementCollection
    @CollectionTable(name = "rule_domains", joinColumns = @JoinColumn(name = "rule_id"))
    @Column(name = "domain")
    private List<String> domains = new ArrayList<>();

    /**
     * Parâmetros de entrada esperados
     */
    @Column(columnDefinition = "TEXT")
    private String inputSchema;

    /**
     * Schema de saída
     */
    @Column(columnDefinition = "TEXT")
    private String outputSchema;

    /**
     * Indica se está ativa
     */
    private boolean active = true;

    /**
     * Tenant
     */
    private String tenantId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RuleType {
        /**
         * Regra de validação
         */
        VALIDATION,
        
        /**
         * Regra de decisão
         */
        DECISION,
        
        /**
         * Regra de transformação
         */
        TRANSFORMATION,
        
        /**
         * Regra de cálculo
         */
        CALCULATION,
        
        /**
         * Regra de enriquecimento
         */
        ENRICHMENT,
        
        /**
         * Regra customizada
         */
        CUSTOM
    }

    public enum RuleStatus {
        DRAFT,
        ACTIVE,
        INACTIVE,
        DEPRECATED
    }
}
