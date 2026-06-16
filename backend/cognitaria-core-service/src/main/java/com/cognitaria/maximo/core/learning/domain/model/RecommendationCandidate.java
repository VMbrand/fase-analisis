package com.cognitaria.maximo.core.learning.domain.model;

import com.cognitaria.maximo.core.learning.domain.enums.ImpactLevel;
import com.cognitaria.maximo.core.learning.domain.enums.RecommendationStatus;
import java.time.Instant;

public record RecommendationCandidate(
        Long id,
        String title,
        String description,
        String recommendationType,
        String reason,
        String evidence,
        ImpactLevel riskLevel,
        boolean requiresHumanApproval,
        RecommendationStatus status,
        Instant createdAt,
        Instant reviewedAt,
        String reviewedBy) {

    public RecommendationCandidate approve(String reviewer, Instant now) {
        requirePending(reviewer);
        return transition(RecommendationStatus.APPROVED, reviewer, now);
    }

    public RecommendationCandidate reject(String reviewer, Instant now) {
        requirePending(reviewer);
        return transition(RecommendationStatus.REJECTED, reviewer, now);
    }

    private RecommendationCandidate transition(RecommendationStatus next, String reviewer, Instant now) {
        return new RecommendationCandidate(id, title, description, recommendationType, reason, evidence,
                riskLevel, true, next, createdAt, now, reviewer.trim());
    }

    private void requirePending(String reviewer) {
        if (reviewer == null || reviewer.isBlank()) {
            throw new IllegalArgumentException("reviewedBy is required");
        }
        if (status != RecommendationStatus.PENDING_REVIEW) {
            throw new IllegalArgumentException("Recommendation is not pending review");
        }
    }
}
