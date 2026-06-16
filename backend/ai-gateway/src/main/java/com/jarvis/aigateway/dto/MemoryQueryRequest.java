package com.jarvis.aigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoryQueryRequest {
    @Builder.Default
    private String memoryType = "PROJECT";

    @Builder.Default
    private String query = "";

    @Builder.Default
    private int limit = 10;
}
