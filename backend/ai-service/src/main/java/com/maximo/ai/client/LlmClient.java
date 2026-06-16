package com.maximo.ai.client;

import reactor.core.publisher.Mono;

/**
 * Interfaz para LLM Clients
 * Abstracción sobre diferentes proveedores de IA
 */
public interface LlmClient {

    /**
     * Obtener nombre del cliente
     */
    String getName();

    /**
     * Verificar si está disponible (credenciales configuradas)
     */
    boolean isAvailable();

    /**
     * Llamar al modelo
     */
    Mono<String> query(String prompt, String model);

    /**
     * Llamar con streaming
     */
    Mono<String> queryStreaming(String prompt, String model);
}
