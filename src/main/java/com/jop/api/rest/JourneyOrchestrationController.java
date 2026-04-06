package com.jop.api.rest;

import com.jop.api.dto.JourneyDTO;
import com.jop.application.orchestrator.JourneyOrchestrator;
import com.jop.domain.model.Journey;
import com.jop.domain.model.JourneyInstance;
import com.jop.domain.repository.JourneyInstanceRepository;
import com.jop.domain.service.JourneyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Controller REST para orquestração de jornadas
 * Endpoints principais da plataforma
 */
@RestController
@RequestMapping("/api/v1/journeys")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Journey Orchestration", description = "APIs para orquestração de jornadas")
public class JourneyOrchestrationController {

    private final JourneyOrchestrator orchestrator;
    private final JourneyService journeyService;
    private final JourneyInstanceRepository instanceRepository;

    @PostMapping("/start")
    @Operation(summary = "Iniciar uma nova jornada", 
               description = "Inicia a execução de uma jornada com os dados fornecidos")
    public Mono<ResponseEntity<JourneyDTO.StartJourneyResponse>> startJourney(
            @Valid @RequestBody JourneyDTO.StartJourneyRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId) {
        
        return Mono.fromCallable(() -> {
            log.info("Starting journey: code={}, businessId={}", 
                    request.getJourneyCode(), request.getBusinessId());
            
            Journey journey = journeyService.findByCode(request.getJourneyCode());
            
            JourneyInstance instance = orchestrator.startJourney(
                journey.getId(),
                request.getInput(),
                request.getBusinessId(),
                userId != null ? userId : "system",
                tenantId != null ? tenantId : request.getTenantId()
            );
            
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(JourneyDTO.StartJourneyResponse.builder()
                    .instanceId(instance.getId().toString())
                    .correlationId(instance.getCorrelationId())
                    .status(instance.getStatus().name())
                    .message("Journey started successfully")
                    .build());
        });
    }

    @GetMapping("/{instanceId}")
    @Operation(summary = "Consultar estado de uma jornada", 
               description = "Retorna o estado atual e histórico de execução de uma jornada")
    public Mono<ResponseEntity<JourneyDTO.JourneyInstanceResponse>> getJourneyStatus(
            @PathVariable UUID instanceId) {
        
        return Mono.fromCallable(() -> {
            log.info("Getting journey status: instanceId={}", instanceId);
            
            JourneyInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Journey instance not found"));
            
            Map<String, Object> input = parseJson(instance.getInput());
            Map<String, Object> output = instance.getOutput() != null ? 
                    parseJson(instance.getOutput()) : null;
            
            return ResponseEntity.ok(JourneyDTO.JourneyInstanceResponse.builder()
                .id(instance.getId().toString())
                .journeyCode(instance.getJourney().getCode())
                .journeyName(instance.getJourney().getName())
                .correlationId(instance.getCorrelationId())
                .businessId(instance.getBusinessId())
                .status(instance.getStatus().name())
                .input(input)
                .output(output)
                .errorCode(instance.getErrorCode())
                .errorDetails(instance.getErrorDetails())
                .durationMs(instance.getDurationMs())
                .createdAt(instance.getCreatedAt() != null ? instance.getCreatedAt().toString() : null)
                .startedAt(instance.getStartedAt() != null ? instance.getStartedAt().toString() : null)
                .completedAt(instance.getCompletedAt() != null ? instance.getCompletedAt().toString() : null)
                .build());
        });
    }

    @GetMapping("/correlation/{correlationId}")
    @Operation(summary = "Buscar jornada por correlation ID")
    public Mono<ResponseEntity<JourneyDTO.JourneyInstanceResponse>> getByCorrelationId(
            @PathVariable String correlationId) {
        
        return Mono.fromCallable(() -> {
            JourneyInstance instance = instanceRepository.findByCorrelationId(correlationId)
                .orElseThrow(() -> new RuntimeException("Journey instance not found"));
            
            Map<String, Object> input = parseJson(instance.getInput());
            Map<String, Object> output = instance.getOutput() != null ? 
                    parseJson(instance.getOutput()) : null;
            
            return ResponseEntity.ok(JourneyDTO.JourneyInstanceResponse.builder()
                .id(instance.getId().toString())
                .correlationId(instance.getCorrelationId())
                .status(instance.getStatus().name())
                .input(input)
                .output(output)
                .build());
        });
    }

    @PostMapping("/{instanceId}/retry")
    @Operation(summary = "Reprocessar uma jornada falha")
    public Mono<ResponseEntity<JourneyDTO.StartJourneyResponse>> retryJourney(
            @PathVariable UUID instanceId) {
        
        return Mono.fromCallable(() -> {
            log.info("Retrying journey: instanceId={}", instanceId);
            
            JourneyInstance original = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new RuntimeException("Journey instance not found"));
            
            Map<String, Object> input = parseJson(original.getInput());
            
            JourneyInstance retryInstance = orchestrator.startJourney(
                original.getJourney().getId(),
                input,
                original.getBusinessId(),
                "system-retry",
                original.getTenantId()
            );
            
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(JourneyDTO.StartJourneyResponse.builder()
                    .instanceId(retryInstance.getId().toString())
                    .correlationId(retryInstance.getCorrelationId())
                    .status(retryInstance.getStatus().name())
                    .message("Journey retry started")
                    .build());
        });
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJson(String json) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = 
                new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(json, Map.class);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }
}
