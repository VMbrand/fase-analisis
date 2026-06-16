package com.cognitaria.maximo.core.knowledge.application.usecase;

import com.cognitaria.maximo.core.knowledge.domain.model.DecisionRecord;
import com.cognitaria.maximo.core.knowledge.domain.model.Insight;
import com.cognitaria.maximo.core.knowledge.domain.model.LearningCategory;
import com.cognitaria.maximo.core.knowledge.domain.model.LearningObservation;
import com.cognitaria.maximo.core.knowledge.domain.model.LessonLearned;
import com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository.DecisionRecordRepository;
import com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository.InsightRepository;
import com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository.LearningObservationRepository;
import com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository.LessonLearnedRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class KnowledgeService {

    private final LearningObservationRepository observations;
    private final DecisionRecordRepository decisions;
    private final InsightRepository insights;
    private final LessonLearnedRepository lessons;

    public KnowledgeService(
            LearningObservationRepository observations,
            DecisionRecordRepository decisions,
            InsightRepository insights,
            LessonLearnedRepository lessons) {
        this.observations = observations;
        this.decisions = decisions;
        this.insights = insights;
        this.lessons = lessons;
    }

    public LearningObservation createObservation(CreateObservation command) {
        return observations.save(new LearningObservation(command.category(), command.title(), command.content(), command.source(), command.confidence()));
    }

    @Transactional(readOnly = true)
    public List<LearningObservation> listObservations() {
        return observations.findAll();
    }

    public DecisionRecord createDecision(CreateDecision command) {
        return decisions.save(new DecisionRecord(command.title(), command.decision(), command.rationale(), command.status()));
    }

    @Transactional(readOnly = true)
    public List<DecisionRecord> listDecisions() {
        return decisions.findAll();
    }

    public Insight createInsight(CreateInsight command) {
        Insight insight = insights.save(new Insight(command.title(), command.summary(), command.impact()));
        lessons.save(new LessonLearned(command.title(), command.summary(), "INSIGHT"));
        return insight;
    }

    @Transactional(readOnly = true)
    public List<LessonLearned> listLessons() {
        return lessons.findAll();
    }

    public record CreateObservation(LearningCategory category, String title, String content, String source, Double confidence) {
    }

    public record CreateDecision(String title, String decision, String rationale, String status) {
    }

    public record CreateInsight(String title, String summary, String impact) {
    }
}
