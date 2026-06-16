package com.jarvis.aigateway.service;

import com.jarvis.aigateway.context.ContextLoader;
import com.jarvis.aigateway.context.ProjectContext;
import com.jarvis.aigateway.dto.AiChatRequest;
import com.jarvis.aigateway.dto.AiChatResponse;
import com.jarvis.aigateway.dto.AutomationIntentRequest;
import com.jarvis.aigateway.dto.AutomationIntentResponse;
import com.jarvis.aigateway.dto.ToolExecutionResult;
import com.jarvis.aigateway.memory.MemoryService;
import com.jarvis.aigateway.provider.AiProvider;
import com.jarvis.aigateway.provider.AiProviderRequest;
import com.jarvis.aigateway.provider.AiProviderResponse;
import com.jarvis.aigateway.provider.ProviderRegistry;
import com.jarvis.aigateway.tool.ToolExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiOrchestratorService {
    private final ContextLoader contextLoader;
    private final MemoryService memoryService;
    private final ProviderRegistry providerRegistry;
    private final ToolExecutor toolExecutor;
    private final NaturalLanguageAutomationService automationService;

    @Value("${jarvis.ai.default-model:}")
    private String defaultModel;

    public AiChatResponse process(AiChatRequest request) {
        ProjectContext context = contextLoader.load();
        memoryService.rememberInteraction(request.getSessionId(), "user", request.getMessage());

        List<ToolExecutionResult> actions = new ArrayList<>();
        List<AutomationIntentResponse> automations = new ArrayList<>();
        String deviceId = resolveDeviceId(request);
        Set<String> allowedTools = resolveAllowedTools(request);

        String normalized = request.getMessage().toLowerCase();
        if ((normalized.contains("estado") || normalized.contains("status"))
            && isAllowed(allowedTools, "get_system_status")) {
            actions.add(toolExecutor.execute("get_system_status", Map.of(), request.getRole(), false));
        }
        if ((normalized.contains("evento") || normalized.contains("eventos") || normalized.contains("events"))
            && isAllowed(allowedTools, "get_last_events")) {
            actions.add(toolExecutor.execute("get_last_events", Map.of("deviceId", deviceId, "limit", 10), request.getRole(), false));
        }
        if (normalized.contains("temperatura") && isAllowed(allowedTools, "read_temperature")) {
            actions.add(toolExecutor.execute("read_temperature", Map.of("deviceId", deviceId), request.getRole(), false));
        }
        if (normalized.contains("distancia") && isAllowed(allowedTools, "read_distance")) {
            actions.add(toolExecutor.execute("read_distance", Map.of("deviceId", deviceId), request.getRole(), false));
        }
        if (normalized.contains("si ")
            && (normalized.contains("activa") || normalized.contains("enciende") || normalized.contains("apaga"))
            && isAllowed(allowedTools, "create_automation")) {
            automations.add(automationService.createFromIntent(AutomationIntentRequest.builder()
                .intent(request.getMessage())
                .userId(request.getUserId())
                .role(request.getRole())
                .dryRun(true)
                .build()));
        }

        Map<String, Object> providerContext = new LinkedHashMap<>();
        providerContext.put("contextSummary", context.compactSummary());
        providerContext.put("memory", memoryService.snapshot(request.getSessionId()));
        providerContext.put("conversationHistory", metadataValue(request, "conversationHistory", List.of()));
        providerContext.put("toolResults", actions);
        providerContext.put("automationProposals", automations);
        providerContext.put("role", request.getRole());
        providerContext.put("inputType", request.getInputType());

        ProviderCompletion completion = completeWithAvailableProvider(request.getProvider(), AiProviderRequest.builder()
            .message(request.getMessage())
            .model(resolveModel(request.getModel()))
            .systemPrompt(buildSystemPrompt(context))
            .context(providerContext)
            .build());
        AiProviderResponse aiResponse = completion.response();

        String response = buildResponse(aiResponse.content(), actions, automations);
        memoryService.rememberInteraction(request.getSessionId(), "assistant", response);

        return AiChatResponse.builder()
            .response(response)
            .provider(aiResponse.provider())
            .model(aiResponse.model())
            .attemptedProviders(completion.attemptedProviders())
            .actionsTaken(actions)
            .automationsCreated(automations)
            .contextLoaded(Map.of(
                "documents", context.documents().keySet(),
                "loadedAt", context.loadedAt().toString()
            ))
            .memoryUpdated(true)
            .suggestions(List.of(
                "Puedo consultar eventos recientes.",
                "Puedo crear una automatizacion en dry-run y luego confirmarla.",
                "Puedo explicar el estado del proyecto usando /context."
            ))
            .build();
    }

    private ProviderCompletion completeWithAvailableProvider(String requestedProvider, AiProviderRequest providerRequest) {
        List<String> attempted = new ArrayList<>();
        Exception lastError = null;

        for (AiProvider provider : providerRegistry.candidates(requestedProvider)) {
            attempted.add(provider.name());
            try {
                return new ProviderCompletion(provider.complete(providerRequest), attempted);
            } catch (Exception ex) {
                lastError = ex;
                log.warn("AI provider {} failed, trying next provider if available: {}", provider.name(), ex.getMessage(), ex);
            }
        }

        String errorMessage = lastError == null ? "No provider attempted" : lastError.getMessage();
        return new ProviderCompletion(AiProviderResponse.builder()
            .provider("none")
            .model(providerRequest.model())
            .content("No pude completar la llamada con ningun proveedor IA disponible. Revisa credenciales, cuota, Ollama local o conectividad.")
            .reasoning("Provider fallback exhausted: " + errorMessage)
            .build(), attempted);
    }

    private record ProviderCompletion(
        AiProviderResponse response,
        List<String> attemptedProviders
    ) {}

    private String resolveModel(String requestedModel) {
        if (requestedModel != null && !requestedModel.isBlank()) {
            return requestedModel;
        }
        return defaultModel == null || defaultModel.isBlank() ? null : defaultModel;
    }

    private String buildSystemPrompt(ProjectContext context) {
        Map<String, String> documents = context.documents();
        return """
            # Identidad
            Eres Maximo, el agente de Cognitaria.

            # Forma de responder
            - Responde en lenguaje claro y breve.
            - No inventes eventos, estados ni acciones.
            - Distingue datos verificados de recomendaciones.
            - No afirmes que una accion se ejecuto si una herramienta fallo.
            - No expongas razonamiento interno, secretos ni detalles innecesarios del proveedor.
            - Las acciones fisicas requieren autorizacion y confirmacion del backend.

            # Proyecto
            %s

            # Estado actual
            %s

            # Arquitectura
            %s

            # Herramientas disponibles
            %s
            """.formatted(
            trim(documents.get("project_context.md"), 5000),
            trim(documents.get("current_state.md"), 3000),
            trim(documents.get("architecture.md"), 3000),
            trim(documents.get("tool_definitions.json"), 2000)
        );
    }

    private String resolveDeviceId(AiChatRequest request) {
        if (request.getMetadata() != null) {
            Object value = request.getMetadata().get("deviceId");
            if (value instanceof String deviceId && !deviceId.isBlank()) {
                return deviceId;
            }
        }
        return "esp32_01";
    }

    private Set<String> resolveAllowedTools(AiChatRequest request) {
        if (request.getMetadata() == null || !request.getMetadata().containsKey("allowedTools")) {
            return Set.of("*");
        }
        Object value = request.getMetadata().get("allowedTools");
        if (!(value instanceof Collection<?> collection)) {
            return Set.of();
        }

        Set<String> allowed = new HashSet<>();
        for (Object item : collection) {
            if (item instanceof String name && !name.isBlank()) {
                allowed.add(name);
            }
        }
        return allowed;
    }

    private Object metadataValue(AiChatRequest request, String key, Object defaultValue) {
        if (request.getMetadata() == null) {
            return defaultValue;
        }
        return request.getMetadata().getOrDefault(key, defaultValue);
    }

    private boolean isAllowed(Set<String> allowedTools, String toolName) {
        return allowedTools.contains("*") || allowedTools.contains(toolName);
    }

    private String trim(String value, int maxLength) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private String buildResponse(
        String providerContent,
        List<ToolExecutionResult> actions,
        List<AutomationIntentResponse> automations
    ) {
        if (!automations.isEmpty()) {
            AutomationIntentResponse automation = automations.get(0);
            return providerContent + " Regla propuesta: " + automation.getCondition() + " -> " + automation.getAction();
        }
        if (!actions.isEmpty()) {
            return providerContent + " Acciones consultivas ejecutadas: " + actions.stream().map(ToolExecutionResult::getTool).toList();
        }
        return providerContent;
    }
}
