package com.cognitaria.maximo.core.knowledge.web.controller;

import com.cognitaria.maximo.core.knowledge.application.usecase.KnowledgeService;
import com.cognitaria.maximo.core.knowledge.domain.model.DecisionRecord;
import com.cognitaria.maximo.core.knowledge.domain.model.Insight;
import com.cognitaria.maximo.core.knowledge.domain.model.LearningCategory;
import com.cognitaria.maximo.core.knowledge.domain.model.LearningObservation;
import com.cognitaria.maximo.core.knowledge.domain.model.LessonLearned;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/observations")
    public ResponseEntity<LearningObservation> createObservation(@Valid @RequestBody CreateObservationRequest request) {
        LearningObservation observation = knowledgeService.createObservation(new KnowledgeService.CreateObservation(
                request.category(), request.title(), request.content(), request.source(), request.confidence()));
        return ResponseEntity.created(URI.create("/api/v1/knowledge/observations/" + observation.getId())).body(observation);
    }

    @GetMapping("/observations")
    public List<LearningObservation> listObservations() {
        return knowledgeService.listObservations();
    }

    @PostMapping("/decisions")
    public ResponseEntity<DecisionRecord> createDecision(@Valid @RequestBody CreateDecisionRequest request) {
        DecisionRecord decision = knowledgeService.createDecision(new KnowledgeService.CreateDecision(
                request.title(), request.decision(), request.rationale(), request.status()));
        return ResponseEntity.created(URI.create("/api/v1/knowledge/decisions/" + decision.getId())).body(decision);
    }

    @GetMapping("/decisions")
    public List<DecisionRecord> listDecisions() {
        return knowledgeService.listDecisions();
    }

    @PostMapping("/insights")
    public ResponseEntity<Insight> createInsight(@Valid @RequestBody CreateInsightRequest request) {
        Insight insight = knowledgeService.createInsight(new KnowledgeService.CreateInsight(request.title(), request.summary(), request.impact()));
        return ResponseEntity.created(URI.create("/api/v1/knowledge/insights/" + insight.getId())).body(insight);
    }

    @GetMapping("/lessons")
    public List<LessonLearned> listLessons() {
        return knowledgeService.listLessons();
    }

    public record CreateObservationRequest(@NotNull LearningCategory category, @NotBlank String title, @NotBlank String content, String source, Double confidence) {
    }

    public record CreateDecisionRequest(@NotBlank String title, @NotBlank String decision, String rationale, String status) {
    }

    public record CreateInsightRequest(@NotBlank String title, @NotBlank String summary, String impact) {
    }
}
