package com.jop.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Representa uma jornada de negócio (template/definição)
 * Uma jornada é um fluxo reutilizável que pode ser instanciado múltiplas vezes
 */
@Entity
@Table(name = "journeys")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Journey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JourneyStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JourneyType type;

    /**
     * Definição do fluxo em JSON/YAML
     * Pode conter: steps, transitions, rules, compensations
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String flowDefinition;

    /**
     * Configurações específicas da jornada
     */
    @Column(columnDefinition = "TEXT")
    private String configuration;

    /**
     * Domínios envolvidos (conta, crédito, cartão, etc)
     */
    @ElementCollection
    @CollectionTable(name = "journey_domains", joinColumns = @JoinColumn(name = "journey_id"))
    @Column(name = "domain")
    private List<String> domains = new ArrayList<>();

    /**
     * Tags para categorização
     */
    @ElementCollection
    @CollectionTable(name = "journey_tags", joinColumns = @JoinColumn(name = "journey_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "journey", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Step> steps = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;

    /**
     * Indica se a jornada está ativa para novas execuções
     */
    private boolean active = true;

    /**
     * Timeout padrão em segundos
     */
    private Integer defaultTimeoutSeconds;

    /**
     * Número máximo de retries
     */
    private Integer maxRetries;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum JourneyStatus {
        DRAFT,
        PUBLISHED,
        DEPRECATED,
        ARCHIVED
    }

    public enum JourneyType {
        ONBOARDING,
        CREDIT,
        CARD,
        PAYMENT,
        INTEGRATION,
        CUSTOM
    }
}
