package com.jop.application.orchestrator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.JourneyInstance;
import com.jop.domain.model.Step;
import com.jop.infrastructure.connector.ConnectorFactory;
import com.jop.infrastructure.connector.ConnectorExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Executor de steps
 * Responsável por executar diferentes tipos de steps
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class StepExecutor {

    private final ConnectorFactory connectorFactory;
    private final ObjectMapper objectMapper;

    /**
     * Executa um step e retorna o output
     */
    public Map<String, Object> execute(Step step, Map<String, Object> context, JourneyInstance instance) {
        log.info("Executing step: code={}, type={}", step.getCode(), step.getType());
        
        return switch (step.getType()) {
            case HTTP_REST -> executeHttpRest(step, context);
            case EVENT_PUBLISH -> executeEventPublish(step, context);
            case RULE_EXECUTION -> executeRule(step, context);
            case DECISION -> executeDecision(step, context);
            case SCRIPT -> executeScript(step, context);
            default -> throw new UnsupportedOperationException("Step type not supported: " + step.getType());
        };
    }

    private Map<String, Object> executeHttpRest(Step step, Map<String, Object> context) {
        if (step.getConnectorId() == null) {
            throw new RuntimeException("Connector ID is required for HTTP_REST step");
        }
        
        ConnectorExecutor executor = connectorFactory.getExecutor(step.getConnectorId());
        return executor.execute(step, context);
    }

    private Map<String, Object> executeEventPublish(Step step, Map<String, Object> context) {
        // Implementar publicação de evento
        log.info("Publishing event: step={}", step.getCode());
        Map<String, Object> result = new HashMap<>();
        result.put("eventPublished", true);
        return result;
    }

    private Map<String, Object> executeRule(Step step, Map<String, Object> context) {
        // Implementar execução de regra
        log.info("Executing rule: step={}", step.getCode());
        Map<String, Object> result = new HashMap<>();
        result.put("ruleExecuted", true);
        return result;
    }

    private Map<String, Object> executeDecision(Step step, Map<String, Object> context) {
        // Implementar decisão condicional
        log.info("Executing decision: step={}", step.getCode());
        Map<String, Object> result = new HashMap<>();
        result.put("decisionMade", true);
        return result;
    }

    private Map<String, Object> executeScript(Step step, Map<String, Object> context) {
        // Implementar execução de script
        log.info("Executing script: step={}", step.getCode());
        Map<String, Object> result = new HashMap<>();
        result.put("scriptExecuted", true);
        return result;
    }
}
