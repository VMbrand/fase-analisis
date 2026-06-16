package com.jarvis.aigateway.agent;

import com.jarvis.aigateway.dto.AiChatRequest;
import com.jarvis.aigateway.dto.AiChatResponse;
import com.jarvis.aigateway.service.AiOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AgentService {
    private final AiOrchestratorService orchestratorService;

    public AgentResponse execute(AgentRequest request) {
        AiChatResponse response = orchestratorService.process(AiChatRequest.builder()
            .message(request.message())
            .sessionId(request.conversationId())
            .userId(request.userId())
            .role("OPERATOR")
            .inputType("text")
            .metadata(metadata(request))
            .build());

        String provider = response.getProvider();
        String status = provider == null || "none".equalsIgnoreCase(provider) || "mock".equalsIgnoreCase(provider)
            ? "DEGRADED"
            : "COMPLETED";

        return new AgentResponse(
            response.getResponse(),
            status,
            provider,
            response.getModel(),
            response.getActionsTaken() == null ? List.of() : response.getActionsTaken(),
            response.getSuggestions() == null ? List.of() : response.getSuggestions(),
            request.correlationId()
        );
    }

    private Map<String, Object> metadata(AgentRequest request) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("source", "conversation-api");
        metadata.put("deviceId", request.deviceId() == null ? "" : request.deviceId());
        metadata.put("allowedTools", request.allowedTools() == null ? List.of() : request.allowedTools());
        metadata.put("conversationHistory", request.history() == null ? List.of() : request.history());
        metadata.put("correlationId", request.correlationId());
        return metadata;
    }
}
