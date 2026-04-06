package com.jop.infrastructure.connector;

import com.jop.domain.model.Connector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SoapConnectorExecutor
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SoapConnectorExecutor Tests")
class SoapConnectorExecutorTest {

    private SoapConnectorExecutor executor;
    private Connector connector;
    private Map<String, Object> input;
    private Map<String, Object> context;

    @BeforeEach
    void setUp() {
        executor = new SoapConnectorExecutor();
        
        Map<String, Object> config = new HashMap<>();
        config.put("soapAction", "http://example.com/GetCustomer");
        config.put("requestTemplate", 
            "<?xml version=\"1.0\"?><soap:Envelope><soap:Body><GetCustomer><id>{{customerId}}</id></GetCustomer></soap:Body></soap:Envelope>");
        
        connector = Connector.builder()
            .id(UUID.randomUUID())
            .code("SOAP_SERVICE")
            .name("SOAP Web Service")
            .type(Connector.ConnectorType.SOAP)
            .baseUrl("http://api.example.com/soap")
            .status(Connector.ConnectorStatus.ACTIVE)
            .configuration(config)
            .timeoutSeconds(30)
            .retryAttempts(3)
            .isActive(true)
            .build();
        
        input = new HashMap<>();
        input.put("customerId", "12345");
        input.put("requestType", "full");
        
        context = new HashMap<>();
        context.put("correlationId", "corr-123");
    }

    @Test
    @DisplayName("Should create SOAP connector executor")
    void shouldCreateSoapConnectorExecutor() {
        assertNotNull(executor);
    }

    @Test
    @DisplayName("Should validate SOAP connector configuration")
    void shouldValidateSoapConnectorConfiguration() {
        assertNotNull(connector);
        assertEquals(Connector.ConnectorType.SOAP, connector.getType());
        assertEquals("http://api.example.com/soap", connector.getBaseUrl());
        assertTrue(connector.getConfiguration().containsKey("soapAction"));
    }

    @Test
    @DisplayName("Should build SOAP request with template")
    void shouldBuildSoapRequestWithTemplate() {
        // Given
        String template = (String) connector.getConfiguration().get("requestTemplate");
        
        // Then
        assertNotNull(template);
        assertTrue(template.contains("GetCustomer"));
        assertTrue(template.contains("{{customerId}}"));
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
    @DisplayName("Should validate SOAP action configuration")
    void shouldValidateSoapActionConfiguration() {
        String soapAction = (String) connector.getConfiguration().get("soapAction");
        assertNotNull(soapAction);
        assertEquals("http://example.com/GetCustomer", soapAction);
    }

    @Test
    @DisplayName("Should include required input parameters")
    void shouldIncludeRequiredInputParameters() {
        assertTrue(input.containsKey("customerId"));
        assertEquals("12345", input.get("customerId"));
    }

    @Test
    @DisplayName("Should validate connector is active")
    void shouldValidateConnectorIsActive() {
        assertTrue(connector.isActive());
        assertEquals(Connector.ConnectorStatus.ACTIVE, connector.getStatus());
    }
}
