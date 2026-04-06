package com.jop.infrastructure.connector;

import com.jop.domain.model.Connector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.core.SoapActionCallback;
import reactor.core.publisher.Mono;

import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Duration;
import java.util.Map;

/**
 * SOAP Web Services connector executor
 * Integrates with SOAP 1.1/1.2 services
 */
@Slf4j
@Component
public class SoapConnectorExecutor implements ConnectorExecutor {

    private final WebServiceTemplate webServiceTemplate;

    public SoapConnectorExecutor() {
        this.webServiceTemplate = new WebServiceTemplate();
        this.webServiceTemplate.setDefaultUri("http://localhost:8080/soap");
    }

    @Override
    public Mono<Map<String, Object>> execute(
            Connector connector,
            String action,
            Map<String, Object> input,
            Map<String, Object> context
    ) {
        log.info("Executing SOAP connector: {} with action: {}", connector.getCode(), action);

        return Mono.fromCallable(() -> {
            try {
                // Build SOAP request
                String soapRequest = buildSoapRequest(connector, action, input);
                
                // Set timeout
                int timeout = (connector.getTimeoutSeconds() != null ? connector.getTimeoutSeconds() : 30) * 1000;
                webServiceTemplate.setReadTimeout(timeout);
                webServiceTemplate.setConnectTimeout(timeout);

                // Set SOAP endpoint
                String endpoint = connector.getBaseUrl() + (action != null ? action : "");
                webServiceTemplate.setDefaultUri(endpoint);

                // Execute SOAP call
                String soapAction = getSoapAction(connector, action);
                StreamSource requestSource = new StreamSource(new StringReader(soapRequest));
                StringWriter responseWriter = new StringWriter();
                StreamResult responseResult = new StreamResult(responseWriter);

                webServiceTemplate.sendSourceAndReceiveToResult(
                    requestSource,
                    soapAction != null ? new SoapActionCallback(soapAction) : null,
                    responseResult
                );

                String soapResponse = responseWriter.toString();
                
                // Parse SOAP response
                Map<String, Object> parsedResponse = parseSoapResponse(soapResponse);

                log.info("SOAP call completed successfully for connector: {}", connector.getCode());
                
                return parsedResponse;
                
            } catch (Exception e) {
                log.error("SOAP call failed for connector: {}", connector.getCode(), e);
                throw new RuntimeException("SOAP execution failed: " + e.getMessage(), e);
            }
        })
        .timeout(Duration.ofSeconds(connector.getTimeoutSeconds() != null ? connector.getTimeoutSeconds() : 30))
        .doOnError(error -> log.error("Error executing SOAP connector: {}", connector.getCode(), error));
    }

    /**
     * Build SOAP request XML
     */
    private String buildSoapRequest(Connector connector, String action, Map<String, Object> input) {
        // Extract template from connector configuration
        String template = (String) connector.getConfiguration().get("requestTemplate");
        
        if (template != null && !template.isEmpty()) {
            // Replace placeholders with actual values
            String request = template;
            for (Map.Entry<String, Object> entry : input.entrySet()) {
                request = request.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
            }
            return request;
        }
        
        // Default SOAP envelope
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" ");
        sb.append("xmlns:ns=\"http://example.com/\">");
        sb.append("<soap:Header/>");
        sb.append("<soap:Body>");
        sb.append("<ns:").append(action != null ? action : "request").append(">");
        
        // Add input parameters
        for (Map.Entry<String, Object> entry : input.entrySet()) {
            sb.append("<").append(entry.getKey()).append(">");
            sb.append(entry.getValue());
            sb.append("</").append(entry.getKey()).append(">");
        }
        
        sb.append("</ns:").append(action != null ? action : "request").append(">");
        sb.append("</soap:Body>");
        sb.append("</soap:Envelope>");
        
        return sb.toString();
    }

    /**
     * Get SOAP action from connector configuration
     */
    private String getSoapAction(Connector connector, String action) {
        if (connector.getConfiguration() != null) {
            Object soapAction = connector.getConfiguration().get("soapAction");
            if (soapAction != null) {
                return String.valueOf(soapAction);
            }
        }
        return action;
    }

    /**
     * Parse SOAP response XML to Map
     */
    private Map<String, Object> parseSoapResponse(String soapResponse) {
        // Simplified parser - in production use proper XML parser (JAXB, DOM, etc.)
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("rawResponse", soapResponse);
        
        // Extract status
        if (soapResponse.contains("Fault")) {
            result.put("success", false);
            result.put("error", extractFaultMessage(soapResponse));
        } else {
            result.put("success", true);
            // Extract body content
            String body = extractBodyContent(soapResponse);
            result.put("body", body);
        }
        
        return result;
    }

    private String extractFaultMessage(String soapResponse) {
        // Simple extraction - improve with XML parser
        int start = soapResponse.indexOf("<faultstring>");
        int end = soapResponse.indexOf("</faultstring>");
        if (start != -1 && end != -1) {
            return soapResponse.substring(start + 13, end);
        }
        return "SOAP Fault occurred";
    }

    private String extractBodyContent(String soapResponse) {
        // Simple extraction - improve with XML parser
        int start = soapResponse.indexOf("<soap:Body>");
        int end = soapResponse.indexOf("</soap:Body>");
        if (start != -1 && end != -1) {
            return soapResponse.substring(start + 11, end);
        }
        return soapResponse;
    }
}
