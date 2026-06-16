package com.jarvis.aigateway.tool;

import com.jarvis.aigateway.security.ActionPermission;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record ToolDefinition(
    String name,
    String description,
    Map<String, String> parameters,
    List<ActionPermission> permissions,
    boolean dangerous,
    boolean requiresConfirmation
) {}
