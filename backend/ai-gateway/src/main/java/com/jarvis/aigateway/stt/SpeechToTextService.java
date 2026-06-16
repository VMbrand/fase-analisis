package com.jarvis.aigateway.stt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class SpeechToTextService {
    private final List<SpeechToTextProvider> providers;

    public SpeechToTextService(List<SpeechToTextProvider> providers) {
        this.providers = providers.stream()
            .sorted(Comparator.comparingInt(this::priority))
            .toList();
    }

    public SpeechToTextResult transcribe(SpeechToTextRequest request) {
        List<String> attempted = new ArrayList<>();
        Exception lastError = null;

        for (SpeechToTextProvider provider : providers) {
            if (!provider.available()) {
                continue;
            }
            attempted.add(provider.name());
            try {
                SpeechToTextResult result = provider.transcribe(request);
                return SpeechToTextResult.builder()
                    .provider(result.provider())
                    .transcript(result.transcript())
                    .mock(result.mock())
                    .error(result.error())
                    .attemptedProviders(attempted)
                    .build();
            } catch (Exception ex) {
                lastError = ex;
                log.warn("STT provider {} failed, trying next provider if available: {}", provider.name(), ex.getMessage());
            }
        }

        String error = lastError == null ? "No STT provider attempted" : lastError.getMessage();
        return SpeechToTextResult.builder()
            .provider("none")
            .transcript("")
            .mock(false)
            .error(error)
            .attemptedProviders(attempted)
            .build();
    }

    private int priority(SpeechToTextProvider provider) {
        return switch (provider.name()) {
            case "openai" -> 0;
            case "mock" -> 100;
            default -> 50;
        };
    }
}
