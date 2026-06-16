package com.jarvis.aigateway.controller;

import com.jarvis.aigateway.learning.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/learning")
@RequiredArgsConstructor
public class LearningController {
    private final LearningService learningService;

    @GetMapping("/patterns")
    public ResponseEntity<Map<String, Object>> patterns() {
        return ResponseEntity.ok(learningService.patterns());
    }

    @GetMapping("/suggestions")
    public ResponseEntity<Map<String, Object>> suggestions() {
        return ResponseEntity.ok(learningService.suggestions());
    }

    @PostMapping("/feedback")
    public ResponseEntity<Map<String, Object>> feedback(@RequestBody Map<String, Object> feedback) {
        return ResponseEntity.ok(learningService.recordFeedback(feedback));
    }
}
