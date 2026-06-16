package com.cognitaria.maximo.core.learning.application.mapper;

import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.DecisionResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.FeedbackResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.InsightResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.ObservationResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.PatternResponse;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.RecommendationResponse;
import com.cognitaria.maximo.core.learning.domain.model.DecisionRecord;
import com.cognitaria.maximo.core.learning.domain.model.FeedbackEntry;
import com.cognitaria.maximo.core.learning.domain.model.Insight;
import com.cognitaria.maximo.core.learning.domain.model.LearningObservation;
import com.cognitaria.maximo.core.learning.domain.model.PatternCandidate;
import com.cognitaria.maximo.core.learning.domain.model.RecommendationCandidate;
import org.springframework.stereotype.Component;

@Component
public class LearningMapper {
    public ObservationResponse toResponse(LearningObservation value) {
        return new ObservationResponse(value.id(), value.sourceType(), value.sourceId(), value.category(),
                value.title(), value.description(), value.confidenceLevel(), value.impactLevel(), value.status(),
                value.createdAt(), value.validatedAt(), value.validatedBy());
    }

    public FeedbackResponse toResponse(FeedbackEntry value) {
        return new FeedbackResponse(value.id(), value.customerId(), value.pilotId(), value.source(),
                value.message(), value.sentiment(), value.category(), value.intensity(), value.createdAt());
    }

    public InsightResponse toResponse(Insight value) {
        return new InsightResponse(value.id(), value.title(), value.description(), value.evidence(),
                value.confidenceLevel(), value.relatedDomain(), value.createdAt(), value.status());
    }

    public DecisionResponse toResponse(DecisionRecord value) {
        return new DecisionResponse(value.id(), value.decision(), value.reason(), value.evidence(),
                value.expectedImpact(), value.result(), value.createdAt(), value.reviewedAt());
    }

    public PatternResponse toResponse(PatternCandidate value) {
        return new PatternResponse(value.id(), value.patternType(), value.description(), value.evidenceCount(),
                value.confidenceScore(), value.firstDetectedAt(), value.lastDetectedAt(), value.status());
    }

    public RecommendationResponse toResponse(RecommendationCandidate value) {
        return new RecommendationResponse(value.id(), value.title(), value.description(),
                value.recommendationType(), value.reason(), value.evidence(), value.riskLevel(),
                value.requiresHumanApproval(), value.status(), value.createdAt(), value.reviewedAt(),
                value.reviewedBy());
    }
}
