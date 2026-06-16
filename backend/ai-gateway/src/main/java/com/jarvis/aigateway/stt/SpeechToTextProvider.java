package com.jarvis.aigateway.stt;

public interface SpeechToTextProvider {
    String name();

    boolean configured();

    boolean available();

    SpeechToTextResult transcribe(SpeechToTextRequest request);
}
