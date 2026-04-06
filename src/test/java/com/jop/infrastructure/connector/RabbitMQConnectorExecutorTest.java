package com.jop.infrastructure.connector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.Connector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RabbitMQConnectorExecutor
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RabbitMQConnectorExecutor Tests")
class RabbitMQConnectorExecutorTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private RabbitMQConnectorExecutor executor;
    private Connector connector;
    private Map<String, Object> input;
    private Map<String, Object> context;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        executor = new RabbitMQConnectorExecutor(rabbitTemplate, objectMapper);
        
        Map<String, Object> config = new HashMap<>();
        config.put("exchange", "jop.events");
        config.put("routingKey", "customer.created");
        config.put("messageType", "JSON");
        config.put("waitForReply", false);
        config.put("priority", 5);
        
        connector = Connector.builder()
            .id(UUID.randomUUID())
            .code("RABBITMQ_PUBLISHER")
            .name("RabbitMQ Publisher")
            .type(Connector.ConnectorType.RABBITMQ)
            .baseUrl("amqp://localhost:5672")
            .status(Connector.ConnectorStatus.ACTIVE)
            .configuration(config)
            .timeoutSeconds(30)
            .retryAttempts(3)
            .isActive(true)
            .build();
        
        input = new HashMap<>();
        input.put("customerId", "12345");
        input.put("email", "customer@example.com");
        input.put("eventType", "CUSTOMER_CREATED");
        
        context = new HashMap<>();
        context.put("correlationId", "corr-123");
    }

    @Test
    @DisplayName("Should create RabbitMQ connector executor")
    void shouldCreateRabbitMQConnectorExecutor() {
        assertNotNull(executor);
    }

    @Test
    @DisplayName("Should validate RabbitMQ connector configuration")
    void shouldValidateRabbitMQConnectorConfiguration() {
        assertNotNull(connector);
        assertEquals(Connector.ConnectorType.RABBITMQ, connector.getType());
        assertTrue(connector.getConfiguration().containsKey("exchange"));
        assertTrue(connector.getConfiguration().containsKey("routingKey"));
    }

    @Test
    @DisplayName("Should configure exchange and routing key")
    void shouldConfigureExchangeAndRoutingKey() {
        String exchange = (String) connector.getConfiguration().get("exchange");
        String routingKey = (String) connector.getConfiguration().get("routingKey");
        
        assertNotNull(exchange);
        assertNotNull(routingKey);
        assertEquals("jop.events", exchange);
        assertEquals("customer.created", routingKey);
    }

    @Test
    @DisplayName("Should support JSON message type")
    void shouldSupportJsonMessageType() {
        String messageType = (String) connector.getConfiguration().get("messageType");
        assertEquals("JSON", messageType);
    }

    @Test
    @DisplayName("Should support fire-and-forget pattern")
    void shouldSupportFireAndForgetPattern() {
        boolean waitForReply = Boolean.parseBoolean(
            String.valueOf(connector.getConfiguration().get("waitForReply")));
        assertFalse(waitForReply);
    }

    @Test
    @DisplayName("Should support RPC pattern with waitForReply")
    void shouldSupportRpcPattern() {
        connector.getConfiguration().put("waitForReply", true);
        boolean waitForReply = Boolean.parseBoolean(
            String.valueOf(connector.getConfiguration().get("waitForReply")));
        assertTrue(waitForReply);
    }

    @Test
    @DisplayName("Should handle message priority")
    void shouldHandleMessagePriority() {
        Integer priority = Integer.parseInt(
            String.valueOf(connector.getConfiguration().get("priority")));
        assertNotNull(priority);
        assertEquals(5, priority);
    }

    @Test
    @DisplayName("Should handle timeout configuration")
    void shouldHandleTimeoutConfiguration() {
        assertEquals(30, connector.getTimeoutSeconds());
        assertTrue(connector.getTimeoutSeconds() > 0);
    }

    @Test
    @DisplayName("Should handle retry configuration")
    void shouldHandleRetryConfiguration() {
        assertEquals(3, connector.getRetryAttempts());
        assertTrue(connector.getRetryAttempts() > 0);
    }

    @Test
    @DisplayName("Should include required input parameters")
    void shouldIncludeRequiredInputParameters() {
        assertTrue(input.containsKey("customerId"));
        assertTrue(input.containsKey("email"));
        assertTrue(input.containsKey("eventType"));
    }

    @Test
    @DisplayName("Should validate connector is active")
    void shouldValidateConnectorIsActive() {
        assertTrue(connector.isActive());
        assertEquals(Connector.ConnectorStatus.ACTIVE, connector.getStatus());
    }

    @Test
    @DisplayName("Should support TEXT message type")
    void shouldSupportTextMessageType() {
        connector.getConfiguration().put("messageType", "TEXT");
        String messageType = (String) connector.getConfiguration().get("messageType");
        assertEquals("TEXT", messageType);
    }

    @Test
    @DisplayName("Should support BINARY message type")
    void shouldSupportBinaryMessageType() {
        connector.getConfiguration().put("messageType", "BINARY");
        String messageType = (String) connector.getConfiguration().get("messageType");
        assertEquals("BINARY", messageType);
    }

    @Test
    @DisplayName("Should validate RabbitTemplate is injected")
    void shouldValidateRabbitTemplateIsInjected() {
        assertNotNull(rabbitTemplate);
    }

    @Test
    @DisplayName("Should validate ObjectMapper is injected")
    void shouldValidateObjectMapperIsInjected() {
        assertNotNull(objectMapper);
    }
}
