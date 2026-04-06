package com.jop.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Eventos base para Event-Driven Architecture
 */
public class JourneyEvents {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyStarted {
        private UUID journeyInstanceId;
        private UUID journeyId;
        private String correlationId;
        private String businessId;
        private Map<String, Object> input;
        private LocalDateTime timestamp;
        private String initiatedBy;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyCompleted {
        private UUID journeyInstanceId;
        private UUID journeyId;
        private String correlationId;
        private String businessId;
        private Map<String, Object> output;
        private Long durationMs;
        private LocalDateTime timestamp;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyFailed {
        private UUID journeyInstanceId;
        private UUID journeyId;
        private String correlationId;
        private String businessId;
        private String errorCode;
        private String errorMessage;
        private String errorDetails;
        private Long durationMs;
        private LocalDateTime timestamp;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JourneyCancelled {
        private UUID journeyInstanceId;
        private UUID journeyId;
        private String correlationId;
        private String reason;
        private LocalDateTime timestamp;
        private String cancelledBy;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepStarted {
        private UUID stepExecutionId;
        private UUID journeyInstanceId;
        private UUID stepId;
        private String stepCode;
        private String stepName;
        private String correlationId;
        private Map<String, Object> input;
        private LocalDateTime timestamp;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepCompleted {
        private UUID stepExecutionId;
        private UUID journeyInstanceId;
        private UUID stepId;
        private String stepCode;
        private String correlationId;
        private Map<String, Object> output;
        private Long durationMs;
        private LocalDateTime timestamp;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepFailed {
        private UUID stepExecutionId;
        private UUID journeyInstanceId;
        private UUID stepId;
        private String stepCode;
        private String correlationId;
        private String errorCode;
        private String errorMessage;
        private Integer attemptNumber;
        private boolean willRetry;
        private LocalDateTime timestamp;
        private String tenantId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepCompensated {
        private UUID stepExecutionId;
        private UUID journeyInstanceId;
        private UUID stepId;
        private String stepCode;
        private String correlationId;
        private LocalDateTime timestamp;
        private String tenantId;
    }
}
