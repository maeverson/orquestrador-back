package com.jop.infrastructure.connector;

import com.jop.domain.model.Connector;
import com.jop.domain.repository.ConnectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Factory para criar executores de conectores
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ConnectorFactory {

    private final ConnectorRepository connectorRepository;
    private final HttpRestConnectorExecutor httpRestConnectorExecutor;
    private final SoapConnectorExecutor soapConnectorExecutor;
    private final RabbitMQConnectorExecutor rabbitMQConnectorExecutor;

    public ConnectorExecutor getExecutor(UUID connectorId) {
        Connector connector = connectorRepository.findById(connectorId)
            .orElseThrow(() -> new RuntimeException("Connector not found: " + connectorId));
        
        if (!connector.isActive() || connector.getStatus() != Connector.ConnectorStatus.ACTIVE) {
            throw new RuntimeException("Connector is not active: " + connectorId);
        }
        
        return switch (connector.getType()) {
            case HTTP_REST -> httpRestConnectorExecutor;
            case SOAP -> soapConnectorExecutor;
            case RABBITMQ -> rabbitMQConnectorExecutor;
            case KAFKA -> throw new UnsupportedOperationException("Kafka connector not yet implemented");
            default -> throw new UnsupportedOperationException("Connector type not supported: " + connector.getType());
        };
    }
}
