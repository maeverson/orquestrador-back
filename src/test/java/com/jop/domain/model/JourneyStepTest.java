package com.jop.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JourneyStep domain entity
 */
@DisplayName("JourneyStep Entity Tests")
class JourneyStepTest {

    private JourneyStep step;
    private UUID stepId;
    private UUID journeyId;
    private UUID connectorId;

    @BeforeEach
    void setUp() {
        stepId = UUID.randomUUID();
        journeyId = UUID.randomUUID();
        connectorId = UUID.randomUUID();
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("url", "/api/customers");
        parameters.put("method", "POST");
        
        step = JourneyStep.builder()
            .id(stepId)
            .journeyId(journeyId)
            .code("CREATE_CUSTOMER")
            .name("Create Customer")
            .description("Create customer in CRM")
            .stepOrder(1)
            .stepType(JourneyStep.StepType.CONNECTOR)
            .connectorId(connectorId)
            .parameters(parameters)
            .retryAttempts(3)
            .timeoutSeconds(30)
            .isCritical(true)
            .isActive(true)
            .build();
    }

    @Test
    @DisplayName("Should create step with required fields")
    void shouldCreateStepWithRequiredFields() {
        assertNotNull(step);
        assertEquals("CREATE_CUSTOMER", step.getCode());
        assertEquals("Create Customer", step.getName());
        assertEquals(1, step.getStepOrder());
        assertEquals(JourneyStep.StepType.CONNECTOR, step.getStepType());
        assertEquals(connectorId, step.getConnectorId());
    }

    @Test
    @DisplayName("Should set and get parameters")
    void shouldSetAndGetParameters() {
        assertNotNull(step.getParameters());
        assertEquals("/api/customers", step.getParameters().get("url"));
        assertEquals("POST", step.getParameters().get("method"));
    }

    @Test
    @DisplayName("Should add new parameter")
    void shouldAddNewParameter() {
        step.getParameters().put("timeout", 5000);
        
        assertEquals(3, step.getParameters().size());
        assertEquals(5000, step.getParameters().get("timeout"));
    }

    @Test
    @DisplayName("Should validate retry configuration")
    void shouldValidateRetryConfiguration() {
        assertEquals(3, step.getRetryAttempts());
        assertTrue(step.getRetryAttempts() > 0);
    }

    @Test
    @DisplayName("Should validate timeout configuration")
    void shouldValidateTimeoutConfiguration() {
        assertEquals(30, step.getTimeoutSeconds());
        assertTrue(step.getTimeoutSeconds() > 0);
    }

    @Test
    @DisplayName("Should mark step as critical")
    void shouldMarkStepAsCritical() {
        assertTrue(step.isCritical());
        
        step.setCritical(false);
        assertFalse(step.isCritical());
    }

    @Test
    @DisplayName("Should activate and deactivate step")
    void shouldActivateAndDeactivateStep() {
        assertTrue(step.isActive());
        
        step.setActive(false);
        assertFalse(step.isActive());
        
        step.setActive(true);
        assertTrue(step.isActive());
    }

    @Test
    @DisplayName("Should update step order")
    void shouldUpdateStepOrder() {
        step.setStepOrder(5);
        assertEquals(5, step.getStepOrder());
    }

    @Test
    @DisplayName("Should handle different step types")
    void shouldHandleDifferentStepTypes() {
        // Test CONNECTOR type
        assertEquals(JourneyStep.StepType.CONNECTOR, step.getStepType());
        
        // Test CONDITION type
        step.setStepType(JourneyStep.StepType.CONDITION);
        assertEquals(JourneyStep.StepType.CONDITION, step.getStepType());
        
        // Test PARALLEL type
        step.setStepType(JourneyStep.StepType.PARALLEL);
        assertEquals(JourneyStep.StepType.PARALLEL, step.getStepType());
        
        // Test WAIT type
        step.setStepType(JourneyStep.StepType.WAIT);
        assertEquals(JourneyStep.StepType.WAIT, step.getStepType());
    }

    @Test
    @DisplayName("Should set condition expression for CONDITION type")
    void shouldSetConditionExpression() {
        step.setStepType(JourneyStep.StepType.CONDITION);
        step.getParameters().put("expression", "${response.status == 'success'}");
        
        assertNotNull(step.getParameters().get("expression"));
        assertEquals("${response.status == 'success'}", step.getParameters().get("expression"));
    }

    @Test
    @DisplayName("Should compare steps by equals and hashCode")
    void shouldCompareSteps() {
        JourneyStep step2 = JourneyStep.builder()
            .id(stepId)
            .code("CREATE_CUSTOMER")
            .name("Create Customer")
            .build();
        
        assertEquals(step, step2);
        assertEquals(step.hashCode(), step2.hashCode());
    }

    @Test
    @DisplayName("Should return string representation")
    void shouldReturnStringRepresentation() {
        String stepString = step.toString();
        
        assertNotNull(stepString);
        assertTrue(stepString.contains("CREATE_CUSTOMER"));
        assertTrue(stepString.contains("Create Customer"));
    }
}
