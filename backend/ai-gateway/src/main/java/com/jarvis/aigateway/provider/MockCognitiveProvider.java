package com.jarvis.aigateway.provider;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
public class MockCognitiveProvider implements AiProvider {
    @Value("${jarvis.ai.mock-fallback:true}")
    private boolean enabled;

    @Override
    public String name() {
        return "mock";
    }

    @Override
    public boolean available() {
        return enabled;
    }

    @Override
    public boolean configured() {
        return enabled;
    }

    @Override
    public String model() {
        return "mock-local";
    }

    @Override
    public AiProviderResponse complete(AiProviderRequest request) {
        return AiProviderResponse.builder()
            .provider(name())
            .model(request.model())
            .content("No hay proveedor IA configurado. Puedo cargar contexto y ejecutar herramientas seguras, pero para conversar con una IA real configura OPENAI_API_KEY o habilita Ollama.")
            .reasoning("Proveedor mock usado como fallback cuando OpenAI/Ollama no estan configurados o disponibles.")
            .build();
    }
}
