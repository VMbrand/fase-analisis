package com.cognitaria.maximo.core.learning.application.dto;

import com.cognitaria.maximo.core.learning.domain.enums.ConfidenceLevel;
import com.cognitaria.maximo.core.learning.domain.enums.ImpactLevel;
import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import com.cognitaria.maximo.core.learning.domain.enums.RecommendationStatus;
import com.cognitaria.maximo.core.learning.domain.enums.SourceType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class LearningDtos {
    private LearningDtos() {
    }

    public record CreateObservationRequest(
            @NotNull SourceType sourceType,
            @NotBlank @Size(max = 160) String sourceId,
            @NotBlank @Size(max = 120) String category,
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 8000) String description,
            @NotNull ConfidenceLevel confidenceLevel,
            @NotNull ImpactLevel impactLevel,
            @NotBlank @Size(max = 120) String originService) {
    }

    public record ValidateRequest(@NotBlank @Size(max = 160) String validatedBy) {
    }

    public record CreateFeedbackRequest(
            Long customerId,
            Long pilotId,
            @NotBlank @Size(max = 120) String source,
            @NotBlank @Size(max = 8000) String message,
            @Size(max = 40) String sentiment,
            @NotBlank @Size(max = 120) String category,
            @Min(1) @Max(5) Integer intensity,
            @NotBlank @Size(max = 120) String originService) {
    }

    public record CreateInsightRequest(
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 8000) String description,
            @NotBlank @Size(max = 8000) String evidence,
            @NotNull ConfidenceLevel confidenceLevel,
            @NotBlank @Size(max = 120) String relatedDomain,
            @NotNull SourceType sourceType,
            @NotBlank @Size(max = 160) String sourceId,
            @NotBlank @Size(max = 120) String originService) {
    }

    public record CreateDecisionRequest(
            @NotBlank @Size(max = 8000) String decision,
            @NotBlank @Size(max = 8000) String reason,
            @NotBlank @Size(max = 8000) String evidence,
            @Size(max = 1000) String expectedImpact,
            @Size(max = 8000) String result,
            @NotNull SourceType sourceType,
            @NotBlank @Size(max = 160) String sourceId,
            @NotBlank @Size(max = 120) String originService) {
    }

    public record CreateRecommendationRequest(
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 8000) String description,
            @NotBlank @Size(max = 120) String recommendationType,
            @NotBlank @Size(max = 8000) String reason,
            @NotBlank @Size(max = 8000) String evidence,
            @NotNull ImpactLevel riskLevel,
            @NotNull SourceType sourceType,
            @NotBlank @Size(max = 160) String sourceId,
            @NotBlank @Size(max = 120) String originService) {
    }

    public record ReviewRecommendationRequest(@NotBlank @Size(max = 160) String reviewedBy) {
    }

    public record DetectPatternRequest(
            @NotBlank @Size(max = 80) String deviceId,
            @NotBlank @Size(max = 120) String eventType,
            @Min(2) @Max(10000) Integer threshold) {
    }

    public record ObservationResponse(
            Long id, SourceType sourceType, String sourceId, String category, String title,
            String description, ConfidenceLevel confidenceLevel, ImpactLevel impactLevel,
            LearningStatus status, Instant createdAt, Instant validatedAt, String validatedBy) {
    }

    public record FeedbackResponse(
            Long id, Long customerId, Long pilotId, String source, String message,
            String sentiment, String category, Integer intensity, Instant createdAt) {
    }

    public record InsightResponse(
            Long id, String title, String description, String evidence,
            ConfidenceLevel confidenceLevel, String relatedDomain, Instant createdAt,
            LearningStatus status) {
    }

    public record DecisionResponse(
            Long id, String decision, String reason, String evidence, String expectedImpact,
            String result, Instant createdAt, Instant reviewedAt) {
    }

    public record PatternResponse(
            Long id, String patternType, String description, long evidenceCount,
            double confidenceScore, Instant firstDetectedAt, Instant lastDetectedAt,
            LearningStatus status) {
    }

    public record RecommendationResponse(
            Long id, String title, String description, String recommendationType,
            String reason, String evidence, ImpactLevel riskLevel,
            boolean requiresHumanApproval, RecommendationStatus status, Instant createdAt,
            Instant reviewedAt, String reviewedBy) {
    }
}
