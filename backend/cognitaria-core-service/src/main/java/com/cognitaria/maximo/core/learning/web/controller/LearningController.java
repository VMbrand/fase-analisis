package com.cognitaria.maximo.core.learning.web.controller;

import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateDecisionRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateFeedbackRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateInsightRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateObservationRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateRecommendationRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.DecisionResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.DetectPatternRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.FeedbackResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.InsightResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.ObservationResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.PatternResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.RecommendationResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.ReviewRecommendationRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.ValidateRequest;
import com.cognitaria.maximo.core.learning.application.mapper.LearningMapper;
import com.cognitaria.maximo.core.learning.application.usecase.LearningApplicationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/learning")
public class LearningController {
    private final LearningApplicationService service;
    private final LearningMapper mapper;

    public LearningController(LearningApplicationService service, LearningMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/observations")
    public ResponseEntity<ObservationResponse> createObservation(@Valid @RequestBody CreateObservationRequest request) {
        ObservationResponse response = mapper.toResponse(service.createObservation(request));
        return ResponseEntity.created(URI.create("/api/v1/learning/observations/" + response.id())).body(response);
    }

    @GetMapping("/observations")
    public List<ObservationResponse> listObservations() {
        return service.listObservations().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/observations/{id}")
    public ObservationResponse getObservation(@PathVariable Long id) {
        return mapper.toResponse(service.getObservation(id));
    }

    @PatchMapping("/observations/{id}/validate")
    public ObservationResponse validateObservation(@PathVariable Long id, @Valid @RequestBody ValidateRequest request) {
        return mapper.toResponse(service.validateObservation(id, request.validatedBy()));
    }

    @PostMapping("/feedback")
    public ResponseEntity<FeedbackResponse> createFeedback(@Valid @RequestBody CreateFeedbackRequest request) {
        FeedbackResponse response = mapper.toResponse(service.createFeedback(request));
        return ResponseEntity.created(URI.create("/api/v1/learning/feedback/" + response.id())).body(response);
    }

    @GetMapping("/feedback")
    public List<FeedbackResponse> listFeedback() {
        return service.listFeedback().stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/insights")
    public ResponseEntity<InsightResponse> createInsight(@Valid @RequestBody CreateInsightRequest request) {
        InsightResponse response = mapper.toResponse(service.createInsight(request));
        return ResponseEntity.created(URI.create("/api/v1/learning/insights/" + response.id())).body(response);
    }

    @GetMapping("/insights")
    public List<InsightResponse> listInsights() {
        return service.listInsights().stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/decisions")
    public ResponseEntity<DecisionResponse> createDecision(@Valid @RequestBody CreateDecisionRequest request) {
        DecisionResponse response = mapper.toResponse(service.createDecision(request));
        return ResponseEntity.created(URI.create("/api/v1/learning/decisions/" + response.id())).body(response);
    }

    @GetMapping("/decisions")
    public List<DecisionResponse> listDecisions() {
        return service.listDecisions().stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/recommendations")
    public ResponseEntity<RecommendationResponse> createRecommendation(
            @Valid @RequestBody CreateRecommendationRequest request) {
        RecommendationResponse response = mapper.toResponse(service.createRecommendation(request));
        return ResponseEntity.created(URI.create("/api/v1/learning/recommendations/" + response.id())).body(response);
    }

    @GetMapping("/recommendations")
    public List<RecommendationResponse> listRecommendations() {
        return service.listRecommendations().stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/recommendations/{id}/approve")
    public RecommendationResponse approveRecommendation(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRecommendationRequest request) {
        return mapper.toResponse(service.approveRecommendation(id, request.reviewedBy()));
    }

    @PatchMapping("/recommendations/{id}/reject")
    public RecommendationResponse rejectRecommendation(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRecommendationRequest request) {
        return mapper.toResponse(service.rejectRecommendation(id, request.reviewedBy()));
    }

    @PostMapping("/patterns/detect")
    public PatternResponse detectPattern(@Valid @RequestBody DetectPatternRequest request) {
        return mapper.toResponse(service.detectPattern(request.deviceId(), request.eventType(), request.threshold()));
    }

    @GetMapping("/patterns")
    public List<PatternResponse> listPatterns() {
        return service.listPatterns().stream().map(mapper::toResponse).toList();
    }
}
