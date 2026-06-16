package com.jarvis.aigateway.stt;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiSpeechToTextProvider implements SpeechToTextProvider {
    private final WebClient.Builder webClientBuilder;

    @Value("${jarvis.ai.openai.api-key:}")
    private String apiKey;

    @Value("${jarvis.ai.openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${jarvis.stt.openai.model:gpt-4o-mini-transcribe}")
    private String model;

    @Value("${jarvis.stt.timeout-ms:90000}")
    private long timeoutMs;

    @Override
    public String name() {
        return "openai";
    }

    @Override
    public boolean configured() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public boolean available() {
        return configured();
    }

    @Override
    public SpeechToTextResult transcribe(SpeechToTextRequest request) {
        if (!available()) {
            throw new IllegalStateException("OPENAI_API_KEY is not configured for STT");
        }

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("model", model);
        builder.part("response_format", "json");
        builder.part("file", new NamedByteArrayResource(request.audioBytes(), safeFilename(request.filename())))
            .contentType(MediaType.parseMediaType(safeContentType(request.contentType())));

        log.info("Calling OpenAI STT - model: {}, traceId: {}, deviceId: {}, bytes: {}",
            model, request.traceId(), request.deviceId(), request.audioBytes().length);

        JsonNode response = webClientBuilder
            .baseUrl(baseUrl)
            .defaultHeader("Authorization", "Bearer " + apiKey)
            .build()
            .post()
            .uri("/audio/transcriptions")
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(BodyInserters.fromMultipartData(builder.build()))
            .retrieve()
            .onStatus(
                status -> status.is4xxClientError() || status.is5xxServerError(),
                clientResponse -> clientResponse.bodyToMono(String.class)
                    .defaultIfEmpty("")
                    .flatMap(body -> Mono.error(new IllegalStateException(describeError(body))))
            )
            .bodyToMono(JsonNode.class)
            .block(Duration.ofMillis(timeoutMs));

        String transcript = response == null ? "" : response.path("text").asText("");
        if (transcript.isBlank()) {
            throw new IllegalStateException("OpenAI STT returned no transcript text");
        }

        return SpeechToTextResult.builder()
            .provider(name())
            .transcript(transcript)
            .mock(false)
            .attemptedProviders(List.of(name()))
            .build();
    }

    private String describeError(String body) {
        String detail = body == null || body.isBlank() ? "empty error body" : body;
        if (detail.contains("insufficient_quota")) {
            return "OpenAI STT insufficient_quota: billing/quota unavailable. Falling back to mock STT.";
        }
        if (detail.contains("invalid_api_key")) {
            return "OpenAI STT invalid_api_key: verify OPENAI_API_KEY.";
        }
        return "OpenAI STT error: " + detail;
    }

    private String safeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "esp32-audio.wav";
        }
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String safeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "audio/wav";
        }
        return contentType;
    }

    private static final class NamedByteArrayResource extends ByteArrayResource {
        private final String filename;

        private NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
