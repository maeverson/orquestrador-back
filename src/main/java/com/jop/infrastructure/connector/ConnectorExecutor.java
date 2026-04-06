package com.jop.infrastructure.connector;

import com.jop.domain.model.Step;

import java.util.Map;

/**
 * Interface base para executores de conectores
 */
public interface ConnectorExecutor {
    
    /**
     * Executa uma chamada usando o conector
     */
    Map<String, Object> execute(Step step, Map<String, Object> context);
    
    /**
     * Valida a configuração do conector
     */
    boolean validateConfiguration();
    
    /**
     * Testa a conectividade
     */
    boolean testConnection();
}
