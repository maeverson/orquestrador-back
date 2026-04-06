package com.jop.api.rest;

import com.jop.api.dto.JourneyDTO;
import com.jop.domain.model.Journey;
import com.jop.domain.service.JourneyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Controller REST para gerenciamento de jornadas (catálogo)
 */
@RestController
@RequestMapping("/api/v1/journey-catalog")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Journey Catalog", description = "APIs para gerenciar o catálogo de jornadas")
public class JourneyCatalogController {

    private final JourneyService journeyService;

    @PostMapping
    @Operation(summary = "Criar uma nova jornada")
    public Mono<ResponseEntity<JourneyDTO.JourneyResponse>> createJourney(
            @Valid @RequestBody JourneyDTO.CreateJourneyRequest request) {
        
        return Mono.fromCallable(() -> {
            log.info("Creating journey: code={}", request.getCode());
            
            Journey journey = Journey.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .flowDefinition(request.getFlowDefinition())
                .type(Journey.JourneyType.valueOf(request.getType() != null ? 
                        request.getType() : "CUSTOM"))
                .domains(request.getDomains())
                .tags(request.getTags())
                .version("1.0")
                .build();
            
            Journey created = journeyService.create(journey);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapToResponse(created));
        });
    }

    @GetMapping
    @Operation(summary = "Listar todas as jornadas ativas")
    public Flux<JourneyDTO.JourneyResponse> listJourneys() {
        return Flux.fromIterable(journeyService.findActivePublished())
            .map(this::mapToResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar jornada por ID")
    public Mono<ResponseEntity<JourneyDTO.JourneyResponse>> getJourney(@PathVariable UUID id) {
        return Mono.fromCallable(() -> {
            Journey journey = journeyService.findById(id);
            return ResponseEntity.ok(mapToResponse(journey));
        });
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma jornada")
    public Mono<ResponseEntity<JourneyDTO.JourneyResponse>> updateJourney(
            @PathVariable UUID id,
            @Valid @RequestBody JourneyDTO.CreateJourneyRequest request) {
        
        return Mono.fromCallable(() -> {
            Journey journey = Journey.builder()
                .name(request.getName())
                .description(request.getDescription())
                .flowDefinition(request.getFlowDefinition())
                .domains(request.getDomains())
                .tags(request.getTags())
                .build();
            
            Journey updated = journeyService.update(id, journey);
            return ResponseEntity.ok(mapToResponse(updated));
        });
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publicar uma jornada")
    public Mono<ResponseEntity<Void>> publishJourney(@PathVariable UUID id) {
        return Mono.fromCallable(() -> {
            journeyService.publish(id);
            return ResponseEntity.ok().<Void>build();
        });
    }

    @PostMapping("/{id}/deprecate")
    @Operation(summary = "Depreciar uma jornada")
    public Mono<ResponseEntity<Void>> deprecateJourney(@PathVariable UUID id) {
        return Mono.fromCallable(() -> {
            journeyService.deprecate(id);
            return ResponseEntity.ok().<Void>build();
        });
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Arquivar uma jornada")
    public Mono<ResponseEntity<Void>> deleteJourney(@PathVariable UUID id) {
        return Mono.fromCallable(() -> {
            journeyService.delete(id);
            return ResponseEntity.ok().<Void>build();
        });
    }

    private JourneyDTO.JourneyResponse mapToResponse(Journey journey) {
        return JourneyDTO.JourneyResponse.builder()
            .id(journey.getId().toString())
            .code(journey.getCode())
            .name(journey.getName())
            .description(journey.getDescription())
            .version(journey.getVersion())
            .status(journey.getStatus().name())
            .type(journey.getType().name())
            .active(journey.isActive())
            .domains(journey.getDomains())
            .createdAt(journey.getCreatedAt() != null ? journey.getCreatedAt().toString() : null)
            .updatedAt(journey.getUpdatedAt() != null ? journey.getUpdatedAt().toString() : null)
            .build();
    }
}
