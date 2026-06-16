package com.cognitaria.maximo.core.learning.application.usecase;

import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateDecisionRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateFeedbackRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateInsightRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateObservationRequest;
import com.cognitaria.maximo.core.learning.application.dto.LearningDtos.CreateRecommendationRequest;
import com.cognitaria.maximo.core.learning.domain.enums.ConfidenceLevel;
import com.cognitaria.maximo.core.learning.domain.enums.ImpactLevel;
import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import com.cognitaria.maximo.core.learning.domain.enums.RecommendationStatus;
import com.cognitaria.maximo.core.learning.domain.enums.SourceType;
import com.cognitaria.maximo.core.learning.domain.model.DecisionRecord;
import com.cognitaria.maximo.core.learning.domain.model.FeedbackEntry;
import com.cognitaria.maximo.core.learning.domain.model.Insight;
import com.cognitaria.maximo.core.learning.domain.model.LearningObservation;
import com.cognitaria.maximo.core.learning.domain.model.LearningSource;
import com.cognitaria.maximo.core.learning.domain.model.PatternCandidate;
import com.cognitaria.maximo.core.learning.domain.model.RecommendationCandidate;
import com.cognitaria.maximo.core.learning.domain.repository.LearningRepository;
import com.cognitaria.maximo.core.learning.domain.service.PatternPolicy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LearningApplicationService implements EventLearningRecorder, PilotLearningRecorder {
    private final LearningRepository repository;
    private final EventEvidencePort eventEvidence;
    private final PatternPolicy patternPolicy;
    private final Clock clock;
    private final int automaticPatternThreshold;

    public LearningApplicationService(
            LearningRepository repository,
            EventEvidencePort eventEvidence,
            @Value("${cognitaria.learning.pattern-threshold:5}") int automaticPatternThreshold) {
        this(repository, eventEvidence, new PatternPolicy(), Clock.systemUTC(), automaticPatternThreshold);
    }

    LearningApplicationService(
            LearningRepository repository,
            EventEvidencePort eventEvidence,
            PatternPolicy patternPolicy,
            Clock clock,
            int automaticPatternThreshold) {
        this.repository = repository;
        this.eventEvidence = eventEvidence;
        this.patternPolicy = patternPolicy;
        this.clock = clock;
        this.automaticPatternThreshold = Math.max(2, automaticPatternThreshold);
    }

    public LearningObservation createObservation(CreateObservationRequest request) {
        Instant now = clock.instant();
        LearningObservation observation = repository.saveObservation(new LearningObservation(
                null, request.sourceType(), request.sourceId(), request.category(), request.title(),
                request.description(), request.confidenceLevel(), request.impactLevel(),
                LearningStatus.CAPTURED, now, null, null));
        saveSource(request.sourceType(), request.sourceId(), request.originService(), now);
        return observation;
    }

    @Transactional(readOnly = true)
    public List<LearningObservation> listObservations() {
        return repository.findObservations();
    }

    @Transactional(readOnly = true)
    public LearningObservation getObservation(Long id) {
        return repository.findObservation(id)
                .orElseThrow(() -> new IllegalArgumentException("Learning observation not found: " + id));
    }

    public LearningObservation validateObservation(Long id, String reviewer) {
        return repository.saveObservation(getObservation(id).validate(reviewer, clock.instant()));
    }

    public FeedbackEntry createFeedback(CreateFeedbackRequest request) {
        Instant now = clock.instant();
        FeedbackEntry feedback = repository.saveFeedback(new FeedbackEntry(null, request.customerId(),
                request.pilotId(), request.source(), request.message(), defaultText(request.sentiment(), "UNCLASSIFIED"),
                request.category(), request.intensity(), now));
        saveSource(SourceType.CUSTOMER_FEEDBACK, String.valueOf(feedback.id()), request.originService(), now);
        return feedback;
    }

    @Transactional(readOnly = true)
    public List<FeedbackEntry> listFeedback() {
        return repository.findFeedback();
    }

    public Insight createInsight(CreateInsightRequest request) {
        Instant now = clock.instant();
        Insight insight = repository.saveInsight(new Insight(null, request.title(), request.description(),
                request.evidence(), request.confidenceLevel(), request.relatedDomain(), now,
                LearningStatus.REVIEW_PENDING));
        saveSource(request.sourceType(), request.sourceId(), request.originService(), now);
        return insight;
    }

    @Transactional(readOnly = true)
    public List<Insight> listInsights() {
        return repository.findInsights();
    }

    public DecisionRecord createDecision(CreateDecisionRequest request) {
        Instant now = clock.instant();
        DecisionRecord decision = repository.saveDecision(new DecisionRecord(null, request.decision(),
                request.reason(), request.evidence(), request.expectedImpact(), request.result(), now, null));
        saveSource(request.sourceType(), request.sourceId(), request.originService(), now);
        return decision;
    }

    @Transactional(readOnly = true)
    public List<DecisionRecord> listDecisions() {
        return repository.findDecisions();
    }

    public RecommendationCandidate createRecommendation(CreateRecommendationRequest request) {
        Instant now = clock.instant();
        RecommendationCandidate recommendation = repository.saveRecommendation(new RecommendationCandidate(
                null, request.title(), request.description(), request.recommendationType(), request.reason(),
                request.evidence(), request.riskLevel(), true, RecommendationStatus.PENDING_REVIEW,
                now, null, null));
        saveSource(request.sourceType(), request.sourceId(), request.originService(), now);
        return recommendation;
    }

    @Transactional(readOnly = true)
    public List<RecommendationCandidate> listRecommendations() {
        return repository.findRecommendations();
    }

    public RecommendationCandidate approveRecommendation(Long id, String reviewer) {
        return repository.saveRecommendation(findRecommendation(id).approve(reviewer, clock.instant()));
    }

    public RecommendationCandidate rejectRecommendation(Long id, String reviewer) {
        return repository.saveRecommendation(findRecommendation(id).reject(reviewer, clock.instant()));
    }

    public PatternCandidate detectPattern(String deviceId, String eventType, Integer requestedThreshold) {
        int threshold = requestedThreshold == null ? automaticPatternThreshold : requestedThreshold;
        long count = eventEvidence.count(deviceId, eventType);
        if (!patternPolicy.hasEnoughEvidence(count, threshold)) {
            throw new IllegalArgumentException("Insufficient evidence for pattern: " + count + "/" + threshold);
        }

        Instant now = clock.instant();
        String patternType = "REPEATED_IOT_EVENT";
        String description = "deviceId=" + deviceId + ";eventType=" + eventType;
        double confidence = patternPolicy.confidence(count, threshold);
        PatternCandidate pattern = repository.findPattern(patternType, description)
                .map(existing -> existing.refresh(count, confidence, now))
                .orElseGet(() -> new PatternCandidate(null, patternType, description, count, confidence,
                        now, now, LearningStatus.REVIEW_PENDING));
        PatternCandidate saved = repository.savePattern(pattern);
        saveSource(SourceType.IOT_EVENT, description, "cognitaria-core-service", now);
        createRecommendationWhenEvidenceIsStrong(saved, threshold, now);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<PatternCandidate> listPatterns() {
        return repository.findPatterns();
    }

    @Override
    public void recordEvent(String deviceId, String eventType) {
        long count = eventEvidence.count(deviceId, eventType);
        if (count >= automaticPatternThreshold) {
            detectPattern(deviceId, eventType, automaticPatternThreshold);
        }
    }

    @Override
    public void recordPilotMetric(Long metricId, Long pilotId, String metricName, BigDecimal value, String unit, Instant measuredAt) {
        Instant now = clock.instant();
        String sourceId = metricId == null ? "pilot:" + pilotId + ":" + metricName + ":" + now : String.valueOf(metricId);
        String description = "Pilot " + pilotId + " measured " + metricName + "=" + value
                + (unit == null || unit.isBlank() ? "" : " " + unit)
                + " at " + (measuredAt == null ? now : measuredAt);
        repository.saveObservation(new LearningObservation(null, SourceType.PILOT_METRIC, sourceId,
                "PILOT_METRIC", "Pilot metric: " + metricName, description, ConfidenceLevel.HIGH,
                ImpactLevel.MEDIUM, LearningStatus.REVIEW_PENDING, now, null, null));
        saveSource(SourceType.PILOT_METRIC, sourceId, "cognitaria-core-service", now);
    }

    private RecommendationCandidate findRecommendation(Long id) {
        return repository.findRecommendation(id)
                .orElseThrow(() -> new IllegalArgumentException("Recommendation not found: " + id));
    }

    private void createRecommendationWhenEvidenceIsStrong(PatternCandidate pattern, int threshold, Instant now) {
        if (pattern.evidenceCount() < threshold * 2L) {
            return;
        }
        String evidence = "pattern:" + pattern.patternType() + ":" + pattern.description();
        if (repository.findPendingRecommendation("INVESTIGATE_REPEATED_EVENT", evidence).isPresent()) {
            return;
        }
        repository.saveRecommendation(new RecommendationCandidate(null,
                "Review repeated IoT event",
                "A repeated event reached the strong-evidence threshold and requires human investigation.",
                "INVESTIGATE_REPEATED_EVENT",
                "Repeated operational evidence may indicate a device condition or configuration issue.",
                evidence,
                ImpactLevel.MEDIUM,
                true,
                RecommendationStatus.PENDING_REVIEW,
                now,
                null,
                null));
    }

    private void saveSource(SourceType type, String referenceId, String originService, Instant now) {
        repository.saveSource(new LearningSource(null, type, referenceId, originService, now));
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
