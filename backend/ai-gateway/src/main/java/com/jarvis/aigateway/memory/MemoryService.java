package com.jarvis.aigateway.memory;

import com.jarvis.aigateway.dto.MemoryQueryRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class MemoryService {
    private final List<MemoryRecord> shortTermMemory = new CopyOnWriteArrayList<>();

    public MemoryRecord rememberInteraction(String sessionId, String role, String content) {
        MemoryRecord record = MemoryRecord.builder()
            .id("stm_" + UUID.randomUUID().toString().substring(0, 8))
            .sessionId(sessionId)
            .type("STM")
            .category("conversation")
            .content(content)
            .metadata(Map.of("role", role))
            .createdAt(Instant.now())
            .build();

        shortTermMemory.add(record);
        return record;
    }

    public List<MemoryRecord> query(MemoryQueryRequest request) {
        String query = request.getQuery() == null ? "" : request.getQuery().toLowerCase();
        int limit = Math.max(1, Math.min(request.getLimit(), 100));

        return shortTermMemory.stream()
            .filter(record -> request.getMemoryType() == null || record.type().equalsIgnoreCase(request.getMemoryType()))
            .filter(record -> query.isBlank() || record.content().toLowerCase().contains(query))
            .sorted(Comparator.comparing(MemoryRecord::createdAt).reversed())
            .limit(limit)
            .toList();
    }

    public Map<String, Object> snapshot(String sessionId) {
        List<MemoryRecord> sessionRecords = shortTermMemory.stream()
            .filter(record -> record.sessionId().equals(sessionId))
            .sorted(Comparator.comparing(MemoryRecord::createdAt).reversed())
            .limit(10)
            .toList();

        return Map.of(
            "memoryType", "STM_IN_MEMORY",
            "sessionId", sessionId,
            "records", new ArrayList<>(sessionRecords),
            "count", sessionRecords.size()
        );
    }
}
