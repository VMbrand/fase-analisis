package com.jarvis.aigateway.stt;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MockSpeechToTextProvider implements SpeechToTextProvider {
    @Override
    public String name() {
        return "mock";
    }

    @Override
    public boolean configured() {
        return true;
    }

    @Override
    public boolean available() {
        return true;
    }

    @Override
    public SpeechToTextResult transcribe(SpeechToTextRequest request) {
        return SpeechToTextResult.builder()
            .provider(name())
            .transcript("Audio recibido desde ESP32. STT mock activo.")
            .mock(true)
            .attemptedProviders(List.of(name()))
            .build();
    }
}
