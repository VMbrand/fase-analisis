package com.jarvis.aigateway.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class ProviderRegistry {
    private static final List<String> AUTO_PRIORITY = List.of("openai", "ollama", "gemini", "mock");

    private final List<AiProvider> providers;
    private final String defaultProvider;

    public ProviderRegistry(
        List<AiProvider> providers,
        @Value("${jarvis.ai.default-provider:mock}") String defaultProvider
    ) {
        this.providers = providers;
        this.defaultProvider = defaultProvider;
    }

    public AiProvider select(String requestedProvider) {
        return candidates(requestedProvider).stream()
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No AI provider is available"));
    }

    public List<AiProvider> candidates(String requestedProvider) {
        if (requestedProvider != null && !requestedProvider.isBlank()) {
            return List.of(findAvailable(requestedProvider)
                .orElseThrow(() -> new IllegalStateException("Requested AI provider is not available: " + requestedProvider)));
        }

        if (defaultProvider != null && !defaultProvider.isBlank() && !"auto".equalsIgnoreCase(defaultProvider)) {
            Optional<AiProvider> configured = findAvailable(defaultProvider);
            if (configured.isPresent() && !"mock".equalsIgnoreCase(configured.get().name())) {
                return withFallbacks(configured.get());
            }
        }

        List<AiProvider> candidates = AUTO_PRIORITY.stream()
            .map(this::findAvailable)
            .flatMap(Optional::stream)
            .toList();

        if (candidates.isEmpty()) {
            throw new IllegalStateException("No AI provider is available");
        }

        return candidates;
    }

    private List<AiProvider> withFallbacks(AiProvider preferred) {
        List<String> fallbackOrder = fallbackOrderFor(preferred.name());
        List<AiProvider> fallbacks = fallbackOrder.stream()
            .map(this::findAvailable)
            .flatMap(Optional::stream)
            .filter(provider -> !provider.name().equalsIgnoreCase(preferred.name()))
            .toList();

        return java.util.stream.Stream.concat(java.util.stream.Stream.of(preferred), fallbacks.stream())
            .toList();
    }

    private List<String> fallbackOrderFor(String preferredName) {
        if ("ollama".equalsIgnoreCase(preferredName)) {
            return List.of("mock");
        }
        if ("openai".equalsIgnoreCase(preferredName)) {
            return List.of("ollama", "mock");
        }
        return AUTO_PRIORITY;
    }

    private Optional<AiProvider> findAvailable(String providerName) {
        return providers.stream()
            .filter(provider -> provider.name().equalsIgnoreCase(providerName))
            .filter(AiProvider::available)
            .findFirst();
    }

    public Map<String, Object> status() {
        Map<String, Object> providerStatus = new LinkedHashMap<>();
        for (AiProvider provider : providers) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("available", provider.available());
            details.put("configured", provider.configured());
            details.put("type", provider.name().equalsIgnoreCase("mock") ? "fallback" : "real");
            if (provider.model() != null && !provider.model().isBlank()) {
                details.put("model", provider.model());
            }
            details.putAll(provider.diagnostics());

            Object diagnosticAvailable = details.get("available");
            if (diagnosticAvailable instanceof Boolean available) {
                details.put("available", available);
            }

            providerStatus.put(provider.name(), details);
        }

        AiProvider selected = select(null);
        return Map.of(
            "defaultProvider", defaultProvider,
            "selectedProvider", selected.name(),
            "selectedModel", selected.model() == null ? "" : selected.model(),
            "selectedType", selected.name().equalsIgnoreCase("mock") ? "fallback" : "real",
            "providers", providerStatus,
            "gemini", Map.of(
                "available", false,
                "configured", false,
                "type", "reserved",
                "status", "not_implemented_in_gateway_yet"
            ));
    }
}
