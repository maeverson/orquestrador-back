package com.jop.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * DTOs para requisições e respostas da API
 */
public class JourneyDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StartJourneyRequest {
        @NotBlank(message = "Journey code is required")
        private String journeyCode;
        
        @NotNull(message = "Input is required")
        private Map<String, Object> input;
        
        private String businessId;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StartJourneyResponse {
        private String instanceId;
        private String correlationId;
        private String status;
        private String message;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyInstanceResponse {
        private String id;
        private String journeyCode;
        private String journeyName;
        private String correlationId;
        private String businessId;
        private String status;
        private Map<String, Object> input;
        private Map<String, Object> output;
        private String errorCode;
        private String errorDetails;
        private Long durationMs;
        private String createdAt;
        private String startedAt;
        private String completedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateJourneyRequest {
        @NotBlank(message = "Code is required")
        private String code;
        
        @NotBlank(message = "Name is required")
        private String name;
        
        private String description;
        
        @NotBlank(message = "Flow definition is required")
        private String flowDefinition;
        
        private String type;
        private java.util.List<String> domains;
        private java.util.List<String> tags;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyResponse {
        private String id;
        private String code;
        private String name;
        private String description;
        private String version;
        private String status;
        private String type;
        private boolean active;
        private java.util.List<String> domains;
        private String createdAt;
        private String updatedAt;
    }
}
