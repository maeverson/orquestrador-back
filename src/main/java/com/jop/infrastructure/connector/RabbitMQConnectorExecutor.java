package com.jop.infrastructure.connector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.Connector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * RabbitMQ connector executor
 * Publishes messages to RabbitMQ exchanges/queues
 */
@Slf4j
@Component
public class RabbitMQConnectorExecutor implements ConnectorExecutor {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public RabbitMQConnectorExecutor(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Map<String, Object>> execute(
            Connector connector,
            String action,
            Map<String, Object> input,
            Map<String, Object> context
    ) {
        log.info("Executing RabbitMQ connector: {} with action: {}", connector.getCode(), action);

        return Mono.fromCallable(() -> {
            try {
                // Get configuration
                Map<String, Object> config = connector.getConfiguration();
                String exchange = (String) config.getOrDefault("exchange", "");
                String routingKey = (String) config.getOrDefault("routingKey", 
                    action != null ? action : "default");
                String messageType = (String) config.getOrDefault("messageType", "JSON");
                boolean waitForReply = Boolean.parseBoolean(
                    String.valueOf(config.getOrDefault("waitForReply", false)));

                // Build message
                Message message = buildMessage(input, messageType, connector);

                // Set timeout
                int timeout = connector.getTimeoutSeconds() != null ? connector.getTimeoutSeconds() : 30;
                rabbitTemplate.setReceiveTimeout(timeout * 1000L);
                
                Map<String, Object> result = new HashMap<>();

                if (waitForReply) {
                    // Send and receive (RPC pattern)
                    log.info("Sending RabbitMQ message with reply to exchange: {}, routingKey: {}", 
                        exchange, routingKey);
                    
                    Message response = rabbitTemplate.sendAndReceive(exchange, routingKey, message);
                    
                    if (response != null) {
                        String responseBody = new String(response.getBody(), StandardCharsets.UTF_8);
                        result.put("success", true);
                        result.put("response", parseResponse(responseBody, messageType));
                        result.put("correlationId", response.getMessageProperties().getCorrelationId());
                    } else {
                        result.put("success", false);
                        result.put("error", "No response received within timeout");
                    }
                } else {
                    // Send only (fire and forget)
                    log.info("Sending RabbitMQ message to exchange: {}, routingKey: {}", 
                        exchange, routingKey);
                    
                    rabbitTemplate.send(exchange, routingKey, message);
                    
                    result.put("success", true);
                    result.put("sent", true);
                    result.put("exchange", exchange);
                    result.put("routingKey", routingKey);
                    result.put("messageId", message.getMessageProperties().getMessageId());
                }

                log.info("RabbitMQ message sent successfully for connector: {}", connector.getCode());
                return result;
                
            } catch (Exception e) {
                log.error("RabbitMQ send failed for connector: {}", connector.getCode(), e);
                throw new RuntimeException("RabbitMQ execution failed: " + e.getMessage(), e);
            }
        })
        .timeout(Duration.ofSeconds(connector.getTimeoutSeconds() != null ? connector.getTimeoutSeconds() : 30))
        .doOnError(error -> log.error("Error executing RabbitMQ connector: {}", connector.getCode(), error));
    }

    /**
     * Build RabbitMQ message from input
     */
    private Message buildMessage(Map<String, Object> input, String messageType, Connector connector) 
            throws Exception {
        byte[] body;
        
        switch (messageType.toUpperCase()) {
            case "JSON":
                body = objectMapper.writeValueAsBytes(input);
                break;
            case "TEXT":
                body = String.valueOf(input.get("text")).getBytes(StandardCharsets.UTF_8);
                break;
            case "BINARY":
                body = (byte[]) input.get("data");
                break;
            default:
                body = objectMapper.writeValueAsBytes(input);
        }

        // Build message with properties
        return MessageBuilder.withBody(body)
            .setContentType(messageType.equalsIgnoreCase("JSON") ? "application/json" : "text/plain")
            .setContentEncoding("UTF-8")
            .setMessageId(java.util.UUID.randomUUID().toString())
            .setTimestamp(new java.util.Date())
            .setPriority(getPriority(connector))
            .build();
    }

    /**
     * Parse response message
     */
    private Object parseResponse(String responseBody, String messageType) throws Exception {
        switch (messageType.toUpperCase()) {
            case "JSON":
                return objectMapper.readValue(responseBody, Map.class);
            case "TEXT":
            default:
                return responseBody;
        }
    }

    /**
     * Get message priority from connector configuration
     */
    private Integer getPriority(Connector connector) {
        if (connector.getConfiguration() != null) {
            Object priority = connector.getConfiguration().get("priority");
            if (priority != null) {
                return Integer.parseInt(String.valueOf(priority));
            }
        }
        return 0;
    }
}
