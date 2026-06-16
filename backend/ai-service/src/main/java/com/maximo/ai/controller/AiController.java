package com.maximo.ai.controller;

import com.maximo.ai.dto.AiQueryDTO;
import com.maximo.ai.service.AiProxyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * REST Controller: AiController
 * 
 * Endpoints:
 * - POST /api/v1/ai/query - Llamar a modelo de IA
 * - POST /api/v1/ai/query/stream - Llamar con streaming
 * - GET /api/v1/ai/models - Listar modelos disponibles
 */
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI", description = "AI model queries and management")
public class AiController {

    private final AiProxyService aiProxyService;

    /**
     * POST /api/v1/ai/query
     * Llamar a modelo de IA
     */
    @PostMapping("/query")
    @Operation(summary = "Query AI model", description = "Send a query to an AI model")
    public Mono<ResponseEntity<AiQueryDTO>> query(
        @RequestBody AiQueryDTO queryDTO
    ) {
        log.info("POST /api/v1/ai/query - model: {}", queryDTO.getModel());

        return aiProxyService.query(queryDTO)
            .map(ResponseEntity::ok)
            .onErrorReturn(ResponseEntity.status(500).build());
    }

    /**
     * POST /api/v1/ai/query/stream
     * Llamar a modelo con streaming
     */
    @PostMapping(value = "/query/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Query AI model with streaming", description = "Send a query with streaming response")
    public Mono<ResponseEntity<?>> queryStream(
        @RequestBody AiQueryDTO queryDTO
    ) {
        log.info("POST /api/v1/ai/query/stream - model: {}", queryDTO.getModel());

        // TODO: Implementar streaming en MVP#3
        return Mono.just(ResponseEntity.ok("Streaming not implemented in MVP#1"));
    }

    /**
     * GET /api/v1/ai/models
     * Listar modelos disponibles
     */
    @GetMapping("/models")
    @Operation(summary = "List available models", description = "Get list of available AI models")
    public ResponseEntity<?> listModels() {
        log.debug("GET /api/v1/ai/models");

        var models = aiProxyService.getAvailableModels();
        return ResponseEntity.ok(models);
    }

    /**
     * GET /api/v1/ai/health
     * Verificar salud de los proveedores
     */
    @GetMapping("/health")
    @Operation(summary = "Check AI providers health", description = "Check health of all AI providers")
    public ResponseEntity<?> health() {
        log.debug("GET /api/v1/ai/health");

        var health = aiProxyService.getProvidersHealth();
        return ResponseEntity.ok(health);
    }
}
