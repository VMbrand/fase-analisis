package com.jarvis.aigateway.controller;

import com.jarvis.aigateway.context.ContextLoader;
import com.jarvis.aigateway.dto.AiChatRequest;
import com.jarvis.aigateway.dto.AiChatResponse;
import com.jarvis.aigateway.dto.AutomationIntentRequest;
import com.jarvis.aigateway.dto.AutomationIntentResponse;
import com.jarvis.aigateway.dto.MemoryQueryRequest;
import com.jarvis.aigateway.dto.ToolCallRequest;
import com.jarvis.aigateway.dto.ToolExecutionResult;
import com.jarvis.aigateway.memory.MemoryRecord;
import com.jarvis.aigateway.memory.MemoryService;
import com.jarvis.aigateway.provider.ProviderRegistry;
import com.jarvis.aigateway.service.AiOrchestratorService;
import com.jarvis.aigateway.service.BackendHttpClient;
import com.jarvis.aigateway.service.NaturalLanguageAutomationService;
import com.jarvis.aigateway.tool.ToolDefinition;
import com.jarvis.aigateway.tool.ToolExecutor;
import com.jarvis.aigateway.tool.ToolRegistry;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiGatewayController {
    private final AiOrchestratorService orchestratorService;
    private final NaturalLanguageAutomationService automationService;
    private final ToolRegistry toolRegistry;
    private final ToolExecutor toolExecutor;
    private final ContextLoader contextLoader;
    private final MemoryService memoryService;
    private final ProviderRegistry providerRegistry;
    private final BackendHttpClient backendHttpClient;

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @Valid @RequestBody AiChatRequest request
    ) {
        request.setUserId(userId);
        request.setRole("OPERATOR");
        return ResponseEntity.ok(orchestratorService.process(request));
    }

    @PostMapping("/automation/create-from-intent")
    public ResponseEntity<AutomationIntentResponse> createAutomationFromIntent(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @Valid @RequestBody AutomationIntentRequest request
    ) {
        request.setUserId(userId);
        request.setRole("OPERATOR");
        request.setDryRun(true);
        AutomationIntentResponse response = automationService.createFromIntent(request);
        return ResponseEntity.status(request.isDryRun() ? HttpStatus.OK : HttpStatus.CREATED).body(response);
    }

    @GetMapping("/tools/available")
    public ResponseEntity<Map<String, Object>> availableTools() {
        List<ToolDefinition> tools = toolRegistry.list();
        return ResponseEntity.ok(Map.of("tools", tools, "total", tools.size()));
    }

    @GetMapping("/providers/status")
    public ResponseEntity<Map<String, Object>> providerStatus() {
        return ResponseEntity.ok(providerRegistry.status());
    }

    @GetMapping("/system/status")
    public ResponseEntity<Map<String, Object>> systemStatus() {
        return ResponseEntity.ok(Map.of(
            "providers", providerRegistry.status(),
            "system", backendHttpClient.systemStatus()
        ));
    }

    @GetMapping("/devices")
    public ResponseEntity<Map<String, Object>> devices() {
        try {
            return ResponseEntity.ok(backendHttpClient.getDevices());
        } catch (Exception ex) {
            return ResponseEntity.ok(Map.of(
                "mode", "failed",
                "count", 0,
                "devices", List.of(),
                "error", ex.getMessage()
            ));
        }
    }

    @PostMapping("/tools/call")
    public ResponseEntity<ToolExecutionResult> callTool(@Valid @RequestBody ToolCallRequest request) {
        return ResponseEntity.ok(toolExecutor.execute(
            request.getName(),
            request.getArguments(),
            "OPERATOR",
            false
        ));
    }

    @GetMapping("/context")
    public ResponseEntity<Map<String, Object>> contextIndex() {
        var context = contextLoader.load();
        return ResponseEntity.ok(Map.of(
            "loadedAt", context.loadedAt(),
            "documents", context.documents().keySet(),
            "summary", context.compactSummary()
        ));
    }

    @GetMapping("/context/{document}")
    public ResponseEntity<Map<String, String>> readContextDocument(@PathVariable String document) {
        return ResponseEntity.ok(Map.of("document", document, "content", contextLoader.readDocument(document)));
    }

    @PostMapping("/memory/query")
    public ResponseEntity<Map<String, Object>> queryMemory(@RequestBody MemoryQueryRequest request) {
        List<MemoryRecord> records = memoryService.query(request);
        return ResponseEntity.ok(Map.of(
            "memoryType", request.getMemoryType(),
            "query", request.getQuery(),
            "results", records,
            "count", records.size()
        ));
    }
}
