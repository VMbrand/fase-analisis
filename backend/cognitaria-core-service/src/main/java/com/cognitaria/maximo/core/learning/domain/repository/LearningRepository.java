package com.cognitaria.maximo.core.learning.domain.repository;

import com.cognitaria.maximo.core.learning.domain.model.DecisionRecord;
import com.cognitaria.maximo.core.learning.domain.model.FeedbackEntry;
import com.cognitaria.maximo.core.learning.domain.model.Insight;
import com.cognitaria.maximo.core.learning.domain.model.LearningObservation;
import com.cognitaria.maximo.core.learning.domain.model.LearningSource;
import com.cognitaria.maximo.core.learning.domain.model.PatternCandidate;
import com.cognitaria.maximo.core.learning.domain.model.RecommendationCandidate;
import java.util.List;
import java.util.Optional;

public interface LearningRepository {
    LearningObservation saveObservation(LearningObservation observation);
    Optional<LearningObservation> findObservation(Long id);
    List<LearningObservation> findObservations();

    LearningSource saveSource(LearningSource source);

    FeedbackEntry saveFeedback(FeedbackEntry feedback);
    List<FeedbackEntry> findFeedback();

    Insight saveInsight(Insight insight);
    List<Insight> findInsights();

    DecisionRecord saveDecision(DecisionRecord decision);
    List<DecisionRecord> findDecisions();

    PatternCandidate savePattern(PatternCandidate pattern);
    Optional<PatternCandidate> findPattern(String patternType, String description);
    List<PatternCandidate> findPatterns();

    RecommendationCandidate saveRecommendation(RecommendationCandidate recommendation);
    Optional<RecommendationCandidate> findRecommendation(Long id);
    Optional<RecommendationCandidate> findPendingRecommendation(String recommendationType, String evidence);
    List<RecommendationCandidate> findRecommendations();
}
