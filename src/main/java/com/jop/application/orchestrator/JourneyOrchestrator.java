package com.jop.application.orchestrator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.event.JourneyEvents;
import com.jop.domain.model.*;
import com.jop.domain.repository.*;
import com.jop.domain.service.DomainEventPublisher;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Motor de orquestração de jornadas
 * Responsável por executar jornadas e coordenar steps
 * Implementa Saga Pattern para transações distribuídas
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class JourneyOrchestrator {

    private final JourneyRepository journeyRepository;
    private final JourneyInstanceRepository journeyInstanceRepository;
    private final StepRepository stepRepository;
    private final StepExecutionRepository stepExecutionRepository;
    private final DomainEventPublisher eventPublisher;
    private final StepExecutor stepExecutor;
    private final ObjectMapper objectMapper;

    /**
     * Inicia uma nova jornada
     */
    @Transactional
    public JourneyInstance startJourney(UUID journeyId, Map<String, Object> input, 
                                       String businessId, String initiatedBy, String tenantId) {
        
        log.info("Starting journey: journeyId={}, businessId={}", journeyId, businessId);
        
        Journey journey = journeyRepository.findById(journeyId)
            .orElseThrow(() -> new RuntimeException("Journey not found: " + journeyId));
        
        if (!journey.isActive() || journey.getStatus() != Journey.JourneyStatus.PUBLISHED) {
            throw new RuntimeException("Journey is not active or published: " + journeyId);
        }
        
        // Criar instância
        String correlationId = UUID.randomUUID().toString();
        JourneyInstance instance = JourneyInstance.builder()
            .journey(journey)
            .correlationId(correlationId)
            .businessId(businessId)
            .status(JourneyInstance.InstanceStatus.PENDING)
            .input(serializeToJson(input))
            .source("api")
            .tenantId(tenantId)
            .initiatedBy(initiatedBy)
            .retryCount(0)
            .isReplay(false)
            .metadata(new HashMap<>())
            .build();
        
        instance = journeyInstanceRepository.save(instance);
        
        // Publicar evento
        eventPublisher.publishJourneyStarted(JourneyEvents.JourneyStarted.builder()
            .journeyInstanceId(instance.getId())
            .journeyId(journeyId)
            .correlationId(correlationId)
            .businessId(businessId)
            .input(input)
            .timestamp(LocalDateTime.now())
            .initiatedBy(initiatedBy)
            .tenantId(tenantId)
            .build());
        
        // Executar de forma assíncrona
        executeJourneyAsync(instance.getId());
        
        return instance;
    }

    /**
     * Executa a jornada de forma assíncrona
     */
    @CircuitBreaker(name = "journeyExecution", fallbackMethod = "handleExecutionFailure")
    @Retry(name = "journeyExecution")
    public CompletableFuture<Void> executeJourneyAsync(UUID instanceId) {
        return CompletableFuture.runAsync(() -> executeJourney(instanceId));
    }

    /**
     * Executa a jornada sincronamente
     */
    @Transactional
    public void executeJourney(UUID instanceId) {
        log.info("Executing journey: instanceId={}", instanceId);
        
        JourneyInstance instance = journeyInstanceRepository.findById(instanceId)
            .orElseThrow(() -> new RuntimeException("Journey instance not found: " + instanceId));
        
        instance.markAsStarted();
        journeyInstanceRepository.save(instance);
        
        try {
            // Obter steps da jornada
            List<Step> steps = stepRepository.findByJourneyIdOrderByExecutionOrder(instance.getJourney().getId());
            
            // Contexto de execução compartilhado
            Map<String, Object> context = new HashMap<>();
            context.putAll(deserializeFromJson(instance.getInput()));
            
            // Executar steps sequencialmente
            for (Step step : steps) {
                if (shouldExecuteStep(step, context)) {
                    executeStep(instance, step, context);
                    
                    // Verificar se houve falha
                    if (instance.getStatus() == JourneyInstance.InstanceStatus.FAILED) {
                        log.warn("Journey failed at step: stepCode={}", step.getCode());
                        compensateJourney(instance);
                        return;
                    }
                }
            }
            
            // Jornada concluída com sucesso
            String output = serializeToJson(context);
            instance.markAsCompleted(output);
            journeyInstanceRepository.save(instance);
            
            eventPublisher.publishJourneyCompleted(JourneyEvents.JourneyCompleted.builder()
                .journeyInstanceId(instance.getId())
                .journeyId(instance.getJourney().getId())
                .correlationId(instance.getCorrelationId())
                .businessId(instance.getBusinessId())
                .output(deserializeFromJson(output))
                .durationMs(instance.getDurationMs())
                .timestamp(LocalDateTime.now())
                .tenantId(instance.getTenantId())
                .build());
            
            log.info("Journey completed successfully: instanceId={}, duration={}ms", 
                    instanceId, instance.getDurationMs());
            
        } catch (Exception e) {
            log.error("Journey execution failed: instanceId={}", instanceId, e);
            instance.markAsFailed("EXECUTION_ERROR", e.getMessage());
            journeyInstanceRepository.save(instance);
            
            eventPublisher.publishJourneyFailed(JourneyEvents.JourneyFailed.builder()
                .journeyInstanceId(instance.getId())
                .journeyId(instance.getJourney().getId())
                .correlationId(instance.getCorrelationId())
                .businessId(instance.getBusinessId())
                .errorCode("EXECUTION_ERROR")
                .errorMessage(e.getMessage())
                .errorDetails(getStackTrace(e))
                .timestamp(LocalDateTime.now())
                .tenantId(instance.getTenantId())
                .build());
            
            compensateJourney(instance);
        }
    }

    /**
     * Executa um step individual
     */
    private void executeStep(JourneyInstance instance, Step step, Map<String, Object> context) {
        log.info("Executing step: stepCode={}, instanceId={}", step.getCode(), instance.getId());
        
        StepExecution execution = StepExecution.builder()
            .journeyInstance(instance)
            .step(step)
            .status(StepExecution.ExecutionStatus.PENDING)
            .input(serializeToJson(context))
            .attemptNumber(1)
            .build();
        
        execution = stepExecutionRepository.save(execution);
        execution.markAsStarted();
        stepExecutionRepository.save(execution);
        
        eventPublisher.publishStepStarted(JourneyEvents.StepStarted.builder()
            .stepExecutionId(execution.getId())
            .journeyInstanceId(instance.getId())
            .stepId(step.getId())
            .stepCode(step.getCode())
            .stepName(step.getName())
            .correlationId(instance.getCorrelationId())
            .input(context)
            .timestamp(LocalDateTime.now())
            .tenantId(instance.getTenantId())
            .build());
        
        try {
            // Delegar execução para o StepExecutor
            Map<String, Object> output = stepExecutor.execute(step, context, instance);
            
            // Atualizar contexto
            context.putAll(output);
            
            execution.markAsCompleted(serializeToJson(output));
            stepExecutionRepository.save(execution);
            
            eventPublisher.publishStepCompleted(JourneyEvents.StepCompleted.builder()
                .stepExecutionId(execution.getId())
                .journeyInstanceId(instance.getId())
                .stepId(step.getId())
                .stepCode(step.getCode())
                .correlationId(instance.getCorrelationId())
                .output(output)
                .durationMs(execution.getDurationMs())
                .timestamp(LocalDateTime.now())
                .tenantId(instance.getTenantId())
                .build());
            
        } catch (Exception e) {
            log.error("Step execution failed: stepCode={}, instanceId={}", step.getCode(), instance.getId(), e);
            
            execution.markAsFailed("STEP_EXECUTION_ERROR", e.getMessage());
            execution.setStackTrace(getStackTrace(e));
            stepExecutionRepository.save(execution);
            
            eventPublisher.publishStepFailed(JourneyEvents.StepFailed.builder()
                .stepExecutionId(execution.getId())
                .journeyInstanceId(instance.getId())
                .stepId(step.getId())
                .stepCode(step.getCode())
                .correlationId(instance.getCorrelationId())
                .errorCode("STEP_EXECUTION_ERROR")
                .errorMessage(e.getMessage())
                .attemptNumber(execution.getAttemptNumber())
                .willRetry(false)
                .timestamp(LocalDateTime.now())
                .tenantId(instance.getTenantId())
                .build());
            
            // Se o step é crítico, falhar a jornada
            if (step.isCritical()) {
                instance.markAsFailed("STEP_FAILURE", "Critical step failed: " + step.getCode());
                journeyInstanceRepository.save(instance);
            }
        }
    }

    /**
     * Verifica se o step deve ser executado baseado em condições
     */
    private boolean shouldExecuteStep(Step step, Map<String, Object> context) {
        if (step.getConditions() == null || step.getConditions().isEmpty()) {
            return true;
        }
        
        // Avaliar condições (implementação simples)
        for (Map.Entry<String, String> condition : step.getConditions().entrySet()) {
            String key = condition.getKey();
            String expectedValue = condition.getValue();
            
            Object actualValue = context.get(key);
            if (actualValue == null || !actualValue.toString().equals(expectedValue)) {
                log.info("Step skipped due to condition: stepCode={}, condition={}={}", 
                        step.getCode(), key, expectedValue);
                return false;
            }
        }
        
        return true;
    }

    /**
     * Executa compensação (Saga Pattern)
     */
    private void compensateJourney(JourneyInstance instance) {
        log.info("Starting journey compensation: instanceId={}", instance.getId());
        
        instance.setStatus(JourneyInstance.InstanceStatus.COMPENSATING);
        journeyInstanceRepository.save(instance);
        
        // Obter execuções bem sucedidas em ordem reversa
        List<StepExecution> completedExecutions = stepExecutionRepository
            .findByJourneyInstanceIdAndStatus(instance.getId(), StepExecution.ExecutionStatus.COMPLETED);
        
        Collections.reverse(completedExecutions);
        
        for (StepExecution execution : completedExecutions) {
            Step step = execution.getStep();
            if (step.getCompensationStepId() != null) {
                try {
                    log.info("Compensating step: stepCode={}", step.getCode());
                    // Executar step de compensação
                    // (implementação específica depende do tipo de compensação)
                    execution.setStatus(StepExecution.ExecutionStatus.COMPENSATED);
                    stepExecutionRepository.save(execution);
                } catch (Exception e) {
                    log.error("Compensation failed for step: stepCode={}", step.getCode(), e);
                }
            }
        }
        
        log.info("Journey compensation completed: instanceId={}", instance.getId());
    }

    private String serializeToJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize data", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> deserializeFromJson(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize data", e);
        }
    }

    private String getStackTrace(Exception e) {
        return Arrays.toString(e.getStackTrace());
    }

    private CompletableFuture<Void> handleExecutionFailure(UUID instanceId, Throwable throwable) {
        log.error("Circuit breaker activated for journey: instanceId={}", instanceId, throwable);
        return CompletableFuture.completedFuture(null);
    }
}
