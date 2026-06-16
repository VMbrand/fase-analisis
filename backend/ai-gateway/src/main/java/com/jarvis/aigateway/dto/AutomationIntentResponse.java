package com.jarvis.aigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationIntentResponse {
    private boolean success;
    private boolean dryRun;
    private String name;
    private String condition;
    private String action;
    private Map<String, Object> parsedIntent;
    private String explanation;
    private Instant createdAt;
}
