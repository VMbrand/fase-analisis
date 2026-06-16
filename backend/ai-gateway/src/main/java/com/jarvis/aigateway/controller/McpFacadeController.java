package com.jarvis.aigateway.controller;

import com.jarvis.aigateway.context.ContextLoader;
import com.jarvis.aigateway.dto.ToolCallRequest;
import com.jarvis.aigateway.tool.ToolExecutor;
import com.jarvis.aigateway.tool.ToolRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpFacadeController {
    private final ToolRegistry toolRegistry;
    private final ToolExecutor toolExecutor;
    private final ContextLoader contextLoader;

    @PostMapping
    public ResponseEntity<Map<String, Object>> handle(@RequestBody Map<String, Object> rpc) {
        String method = String.valueOf(rpc.getOrDefault("method", ""));
        Object id = rpc.get("id");
        Object result = switch (method) {
            case "tools/list" -> Map.of("tools", toolRegistry.list());
            case "tools/call" -> callTool(rpc);
            case "resources/list" -> Map.of("resources", contextLoader.load().documents().keySet());
            case "resources/read" -> readResource(rpc);
            case "prompts/list" -> Map.of("prompts", new String[]{"jarvis_system", "automation_builder", "safety_reviewer"});
            default -> Map.of("error", "Unsupported MCP method: " + method);
        };

        return ResponseEntity.ok(Map.of(
            "jsonrpc", "2.0",
            "id", id,
            "result", result
        ));
    }

    @SuppressWarnings("unchecked")
    private Object callTool(Map<String, Object> rpc) {
        Map<String, Object> params = (Map<String, Object>) rpc.getOrDefault("params", Map.of());
        String name = String.valueOf(params.get("name"));
        Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", Map.of());
        return toolExecutor.execute(name, arguments, "OPERATOR", false);
    }

    @SuppressWarnings("unchecked")
    private Object readResource(Map<String, Object> rpc) {
        Map<String, Object> params = (Map<String, Object>) rpc.getOrDefault("params", Map.of());
        String uri = String.valueOf(params.getOrDefault("uri", "context://project_context"));
        String document = uri.replace("context://", "") + ".md";
        if (uri.endsWith(".json")) {
            document = uri.replace("context://", "");
        }
        return Map.of("uri", uri, "text", contextLoader.readDocument(document));
    }
}
