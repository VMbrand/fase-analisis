package com.jarvis.aigateway.context;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ContextLoader {
    private static final List<String> CONTEXT_FILES = List.of(
        "project_context.md",
        "architecture.md",
        "hardware_map.md",
        "api_contracts.md",
        "current_state.md",
        "memory.md",
        "roadmap.md",
        "security_policies.md",
        "event_schema.md",
        "tool_definitions.json",
        "esp32_protocol.md"
    );

    private final Path rootPath;

    public ContextLoader(@Value("${jarvis.context.root-path:../../context}") String rootPath) {
        this.rootPath = Path.of(rootPath).normalize();
    }

    public ProjectContext load() {
        Map<String, String> documents = new LinkedHashMap<>();
        for (String file : CONTEXT_FILES) {
            Path path = rootPath.resolve(file).normalize();
            documents.put(file, readFile(path));
        }

        return ProjectContext.builder()
            .loadedAt(Instant.now())
            .documents(documents)
            .build();
    }

    public String readDocument(String document) {
        if (!CONTEXT_FILES.contains(document)) {
            throw new IllegalArgumentException("Unsupported context document: " + document);
        }
        return readFile(rootPath.resolve(document).normalize());
    }

    private String readFile(Path path) {
        try {
            if (!Files.exists(path)) {
                log.warn("Context document does not exist yet: {}", path);
                return "";
            }
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot load context document: " + path, ex);
        }
    }
}
