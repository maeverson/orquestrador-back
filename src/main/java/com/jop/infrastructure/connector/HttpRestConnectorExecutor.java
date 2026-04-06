package com.jop.infrastructure.connector;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jop.domain.model.Connector;
import com.jop.domain.model.Step;
import com.jop.domain.repository.ConnectorRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Executor para conectores HTTP REST
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class HttpRestConnectorExecutor implements ConnectorExecutor {

    private final ConnectorRepository connectorRepository;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Override
    @CircuitBreaker(name = "httpConnector", fallbackMethod = "fallback")
    @Retry(name = "httpConnector")
    public Map<String, Object> execute(Step step, Map<String, Object> context) {
        Connector connector = connectorRepository.findById(step.getConnectorId())
            .orElseThrow(() -> new RuntimeException("Connector not found: " + step.getConnectorId()));
        
        log.info("Executing HTTP REST call: connector={}, action={}", connector.getCode(), step.getAction());
        
        WebClient webClient = buildWebClient(connector);
        
        // Construir URL
        String url = connector.getBaseUrl() + step.getAction();
        
        // Extrair método HTTP da configuração (padrão: POST)
        String method = extractHttpMethod(step);
        
        // Preparar body
        Map<String, Object> requestBody = prepareRequestBody(step, context);
        
        try {
            // Executar requisição
            String response = switch (method.toUpperCase()) {
                case "GET" -> webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(connector.getDefaultTimeoutSeconds() != null ? 
                            connector.getDefaultTimeoutSeconds() : 30))
                    .block();
                    
                case "POST" -> webClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(connector.getDefaultTimeoutSeconds() != null ? 
                            connector.getDefaultTimeoutSeconds() : 30))
                    .block();
                    
                case "PUT" -> webClient.put()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(connector.getDefaultTimeoutSeconds() != null ? 
                            connector.getDefaultTimeoutSeconds() : 30))
                    .block();
                    
                case "DELETE" -> webClient.delete()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(connector.getDefaultTimeoutSeconds() != null ? 
                            connector.getDefaultTimeoutSeconds() : 30))
                    .block();
                    
                default -> throw new UnsupportedOperationException("HTTP method not supported: " + method);
            };
            
            // Parse response
            return parseResponse(response);
            
        } catch (Exception e) {
            log.error("HTTP call failed: connector={}, action={}", connector.getCode(), step.getAction(), e);
            throw new RuntimeException("HTTP call failed", e);
        }
    }

    @Override
    public boolean validateConfiguration() {
        return true;
    }

    @Override
    public boolean testConnection() {
        return true;
    }

    private WebClient buildWebClient(Connector connector) {
        WebClient.Builder builder = webClientBuilder.clone();
        
        // Adicionar headers padrão
        if (connector.getDefaultHeaders() != null) {
            builder.defaultHeaders(headers -> 
                connector.getDefaultHeaders().forEach(headers::add)
            );
        }
        
        return builder.build();
    }

    private String extractHttpMethod(Step step) {
        try {
            Map<String, Object> config = objectMapper.readValue(step.getConfiguration(), Map.class);
            return (String) config.getOrDefault("method", "POST");
        } catch (Exception e) {
            return "POST";
        }
    }

    private Map<String, Object> prepareRequestBody(Step step, Map<String, Object> context) {
        // Se houver inputMapping, usar ele para transformar o contexto
        if (step.getInputMapping() != null && !step.getInputMapping().isEmpty()) {
            try {
                // Implementação simplificada - em produção, usar JSONPath ou similar
                return objectMapper.readValue(step.getInputMapping(), Map.class);
            } catch (Exception e) {
                log.warn("Failed to parse input mapping, using context as is", e);
            }
        }
        return new HashMap<>(context);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseResponse(String response) {
        try {
            return objectMapper.readValue(response, Map.class);
        } catch (Exception e) {
            // Se não conseguir parsear como JSON, retornar como string
            Map<String, Object> result = new HashMap<>();
            result.put("response", response);
            return result;
        }
    }

    private Map<String, Object> fallback(Step step, Map<String, Object> context, Throwable throwable) {
        log.error("Circuit breaker activated for HTTP connector: step={}", step.getCode(), throwable);
        Map<String, Object> result = new HashMap<>();
        result.put("error", "Circuit breaker activated");
        result.put("message", throwable.getMessage());
        return result;
    }
}
