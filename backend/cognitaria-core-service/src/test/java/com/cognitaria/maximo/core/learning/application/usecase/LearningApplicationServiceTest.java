package com.cognitaria.maximo.core.learning.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateFeedbackRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateInsightRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateObservationRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateRecommendationRequest;
import com.cognitaria.maximo.core.learning.domain.enums.ConfidenceLevel;
import com.cognitaria.maximo.core.learning.domain.enums.ImpactLevel;
import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import com.cognitaria.maximo.core.learning.domain.enums.RecommendationStatus;
import com.cognitaria.maximo.core.learning.domain.enums.SourceType;
import com.cognitaria.maximo.core.learning.domain.model.FeedbackEntry;
import com.cognitaria.maximo.core.learning.domain.model.Insight;
import com.cognitaria.maximo.core.learning.domain.model.LearningObservation;
import com.cognitaria.maximo.core.learning.domain.model.PatternCandidate;
import com.cognitaria.maximo.core.learning.domain.model.RecommendationCandidate;
import com.cognitaria.maximo.core.learning.domain.repository.LearningRepository;
import com.cognitaria.maximo.core.learning.domain.service.PatternPolicy;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LearningApplicationServiceTest {
    private static final Instant NOW = Instant.parse("2026-06-11T12:00:00Z");
    private LearningRepository repository;
    private EventEvidencePort eventEvidence;
    private LearningApplicationService service;

    @BeforeEach
    void setUp() {
        repository = mock(LearningRepository.class);
        eventEvidence = mock(EventEvidencePort.class);
        service = new LearningApplicationService(repository, eventEvidence, new PatternPolicy(),
                Clock.fixed(NOW, ZoneOffset.UTC), 5);
    }

    @Test
    void createsLearningObservation() {
        when(repository.saveObservation(any())).thenAnswer(invocation -> withObservationId(invocation.getArgument(0)));

        LearningObservation result = service.createObservation(new CreateObservationRequest(
                SourceType.SYSTEM_INCIDENT, "incident-10", "RELIABILITY", "Repeated disconnect",
                "The device disconnected three times.", ConfidenceLevel.MEDIUM, ImpactLevel.HIGH,
                "cognitaria-core-service"));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo(LearningStatus.CAPTURED);
        assertThat(result.sourceId()).isEqualTo("incident-10");
    }

    @Test
    void createsFeedbackEntry() {
        when(repository.saveFeedback(any())).thenAnswer(invocation -> {
            FeedbackEntry value = invocation.getArgument(0);
            return new FeedbackEntry(2L, value.customerId(), value.pilotId(), value.source(),
                    value.message(), value.sentiment(), value.category(), value.intensity(), value.createdAt());
        });

        FeedbackEntry result = service.createFeedback(new CreateFeedbackRequest(
                10L, 20L, "PILOT", "The alert arrived late.", "NEGATIVE",
                "LATENCY", 4, "cognitaria-core-service"));

        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.category()).isEqualTo("LATENCY");
    }

    @Test
    void createsInsightInReview() {
        when(repository.saveInsight(any())).thenAnswer(invocation -> {
            Insight value = invocation.getArgument(0);
            return new Insight(3L, value.title(), value.description(), value.evidence(),
                    value.confidenceLevel(), value.relatedDomain(), value.createdAt(), value.status());
        });

        Insight result = service.createInsight(new CreateInsightRequest(
                "Connectivity concentration", "Most failures share one firmware version.",
                "events:10,11,12", ConfidenceLevel.MEDIUM, "Device Learning",
                SourceType.IOT_EVENT, "event-group-1", "cognitaria-core-service"));

        assertThat(result.id()).isEqualTo(3L);
        assertThat(result.status()).isEqualTo(LearningStatus.REVIEW_PENDING);
    }

    @Test
    void createsRecommendationPendingHumanReview() {
        when(repository.saveRecommendation(any())).thenAnswer(invocation ->
                withRecommendationId(invocation.getArgument(0)));

        RecommendationCandidate result = service.createRecommendation(new CreateRecommendationRequest(
                "Review WiFi configuration", "Inspect the retry policy.", "DEVICE_REVIEW",
                "Repeated offline events.", "pattern:offline-1", ImpactLevel.MEDIUM,
                SourceType.IOT_EVENT, "offline-1", "cognitaria-core-service"));

        assertThat(result.status()).isEqualTo(RecommendationStatus.PENDING_REVIEW);
        assertThat(result.requiresHumanApproval()).isTrue();
    }

    @Test
    void approvesRecommendation() {
        RecommendationCandidate pending = pendingRecommendation(5L);
        when(repository.findRecommendation(5L)).thenReturn(Optional.of(pending));
        when(repository.saveRecommendation(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RecommendationCandidate result = service.approveRecommendation(5L, "reviewer@cognitaria");

        assertThat(result.status()).isEqualTo(RecommendationStatus.APPROVED);
        assertThat(result.reviewedBy()).isEqualTo("reviewer@cognitaria");
    }

    @Test
    void rejectsRecommendation() {
        RecommendationCandidate pending = pendingRecommendation(6L);
        when(repository.findRecommendation(6L)).thenReturn(Optional.of(pending));
        when(repository.saveRecommendation(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RecommendationCandidate result = service.rejectRecommendation(6L, "reviewer@cognitaria");

        assertThat(result.status()).isEqualTo(RecommendationStatus.REJECTED);
    }

    @Test
    void detectsPatternFromRepeatedEvents() {
        when(eventEvidence.count("esp32-1", "wifi_offline")).thenReturn(7L);
        when(repository.findPattern(any(), any())).thenReturn(Optional.empty());
        when(repository.savePattern(any())).thenAnswer(invocation -> {
            PatternCandidate value = invocation.getArgument(0);
            return new PatternCandidate(7L, value.patternType(), value.description(), value.evidenceCount(),
                    value.confidenceScore(), value.firstDetectedAt(), value.lastDetectedAt(), value.status());
        });

        PatternCandidate result = service.detectPattern("esp32-1", "wifi_offline", 5);

        assertThat(result.evidenceCount()).isEqualTo(7L);
        assertThat(result.status()).isEqualTo(LearningStatus.REVIEW_PENDING);
        assertThat(result.confidenceScore()).isBetween(0.0, 1.0);
    }

    private LearningObservation withObservationId(LearningObservation value) {
        return new LearningObservation(1L, value.sourceType(), value.sourceId(), value.category(),
                value.title(), value.description(), value.confidenceLevel(), value.impactLevel(),
                value.status(), value.createdAt(), value.validatedAt(), value.validatedBy());
    }

    private RecommendationCandidate withRecommendationId(RecommendationCandidate value) {
        return new RecommendationCandidate(4L, value.title(), value.description(), value.recommendationType(),
                value.reason(), value.evidence(), value.riskLevel(), value.requiresHumanApproval(),
                value.status(), value.createdAt(), value.reviewedAt(), value.reviewedBy());
    }

    private RecommendationCandidate pendingRecommendation(Long id) {
        return new RecommendationCandidate(id, "Title", "Description", "TYPE", "Reason", "Evidence",
                ImpactLevel.LOW, true, RecommendationStatus.PENDING_REVIEW, NOW, null, null);
    }
}
