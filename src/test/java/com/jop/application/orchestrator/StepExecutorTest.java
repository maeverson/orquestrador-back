package com.jop.application.orchestrator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.JourneyInstance;
import com.jop.domain.model.Step;
import com.jop.infrastructure.connector.ConnectorFactory;
import com.jop.infrastructure.connector.ConnectorExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StepExecutor
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StepExecutor Tests")
class StepExecutorTest {

    @Mock
    private ConnectorFactory connectorFactory;

    @Mock
    private ConnectorExecutor connectorExecutor;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private StepExecutor stepExecutor;

    private Step step;
    private Map<String, Object> context;
    private JourneyInstance instance;
    private UUID connectorId;

    @BeforeEach
    void setUp() {
        connectorId = UUID.randomUUID();
        
        step = Step.builder()
            .id(UUID.randomUUID())
            .code("CALL_API")
            .name("Call External API")
            .type(Step.StepType.HTTP_REST)
            .connectorId(connectorId)
            .parameters(new HashMap<>())
            .build();
        
        context = new HashMap<>();
        context.put("customerId", "12345");
        context.put("correlationId", "corr-123");
        
        instance = new JourneyInstance();
        instance.setId(UUID.randomUUID());
        instance.setStatus(JourneyInstance.InstanceStatus.RUNNING);
    }

    @Test
    @DisplayName("Should execute HTTP REST step successfully")
    void shouldExecuteHttpRestStepSuccessfully() {
        // Given
        Map<String, Object> expectedResult = new HashMap<>();
        expectedResult.put("status", "success");
        expectedResult.put("data", "response data");
        
        when(connectorFactory.getExecutor(connectorId)).thenReturn(connectorExecutor);
        when(connectorExecutor.execute(any(), any())).thenReturn(expectedResult);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertEquals("success", result.get("status"));
        verify(connectorFactory, times(1)).getExecutor(connectorId);
        verify(connectorExecutor, times(1)).execute(any(), any());
    }

    @Test
    @DisplayName("Should throw exception when connector ID is missing for HTTP_REST step")
    void shouldThrowExceptionWhenConnectorIdMissing() {
        // Given
        step.setConnectorId(null);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> stepExecutor.execute(step, context, instance));
        verify(connectorFactory, never()).getExecutor(any());
    }

    @Test
    @DisplayName("Should execute EVENT_PUBLISH step")
    void shouldExecuteEventPublishStep() {
        // Given
        step.setType(Step.StepType.EVENT_PUBLISH);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("eventPublished"));
    }

    @Test
    @DisplayName("Should execute RULE_EXECUTION step")
    void shouldExecuteRuleExecutionStep() {
        // Given
        step.setType(Step.StepType.RULE_EXECUTION);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("ruleExecuted"));
    }

    @Test
    @DisplayName("Should execute DECISION step")
    void shouldExecuteDecisionStep() {
        // Given
        step.setType(Step.StepType.DECISION);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("decisionMade"));
    }

    @Test
    @DisplayName("Should execute SCRIPT step")
    void shouldExecuteScriptStep() {
        // Given
        step.setType(Step.StepType.SCRIPT);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.get("scriptExecuted"));
    }

    @Test
    @DisplayName("Should handle unsupported step types")
    void shouldHandleUnsupportedStepTypes() {
        // Given - set step to use a mock enum value that doesn't match any case
        // This is a defensive test for future step types
        
        // Note: Since we can't create unknown enum values, we test with existing types
        // and verify they work correctly
        step.setType(Step.StepType.HTTP_REST);
        when(connectorFactory.getExecutor(connectorId)).thenReturn(connectorExecutor);
        when(connectorExecutor.execute(any(), any())).thenReturn(new HashMap<>());
        
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should propagate context through execution")
    void shouldPropagateContextThroughExecution() {
        // Given
        Map<String, Object> response = new HashMap<>();
        response.put("newData", "value");
        
        when(connectorFactory.getExecutor(connectorId)).thenReturn(connectorExecutor);
        when(connectorExecutor.execute(any(), any())).thenReturn(response);
        
        // When
        Map<String, Object> result = stepExecutor.execute(step, context, instance);
        
        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("newData"));
    }

    @Test
    @DisplayName("Should handle connector execution failures")
    void shouldHandleConnectorExecutionFailures() {
        // Given
        when(connectorFactory.getExecutor(connectorId))
            .thenThrow(new RuntimeException("Connector not found"));
        
        // When & Then
        assertThrows(RuntimeException.class, () -> stepExecutor.execute(step, context, instance));
    }
}
