package com.cognitaria.maximo.core.learning.infrastructure.repository;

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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class LearningJdbcRepository implements LearningRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public LearningJdbcRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public LearningObservation saveObservation(LearningObservation value) {
        MapSqlParameterSource params = observationParams(value);
        if (value.id() == null) {
            long id = insert("""
                    INSERT INTO cle_learning_observations
                    (source_type, source_id, category, title, description, confidence_level,
                     impact_level, status, created_at, validated_at, validated_by)
                    VALUES (:sourceType, :sourceId, :category, :title, :description, :confidenceLevel,
                            :impactLevel, :status, :createdAt, :validatedAt, :validatedBy)
                    """, params);
            return new LearningObservation(id, value.sourceType(), value.sourceId(), value.category(),
                    value.title(), value.description(), value.confidenceLevel(), value.impactLevel(),
                    value.status(), value.createdAt(), value.validatedAt(), value.validatedBy());
        }
        params.addValue("id", value.id());
        jdbc.update("""
                UPDATE cle_learning_observations
                SET source_type=:sourceType, source_id=:sourceId, category=:category, title=:title,
                    description=:description, confidence_level=:confidenceLevel, impact_level=:impactLevel,
                    status=:status, validated_at=:validatedAt, validated_by=:validatedBy
                WHERE id=:id
                """, params);
        return value;
    }

    @Override
    public Optional<LearningObservation> findObservation(Long id) {
        return first(jdbc.query("SELECT * FROM cle_learning_observations WHERE id=:id",
                Map.of("id", id), observationMapper()));
    }

    @Override
    public List<LearningObservation> findObservations() {
        return jdbc.query("SELECT * FROM cle_learning_observations ORDER BY created_at DESC",
                Map.of(), observationMapper());
    }

    @Override
    public LearningSource saveSource(LearningSource value) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("type", value.type().name())
                .addValue("referenceId", value.referenceId())
                .addValue("originService", value.originService())
                .addValue("createdAt", timestamp(value.createdAt()));
        long id = insert("""
                INSERT INTO cle_learning_sources (type, reference_id, origin_service, created_at)
                VALUES (:type, :referenceId, :originService, :createdAt)
                """, params);
        return new LearningSource(id, value.type(), value.referenceId(), value.originService(), value.createdAt());
    }

    @Override
    public FeedbackEntry saveFeedback(FeedbackEntry value) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("customerId", value.customerId())
                .addValue("pilotId", value.pilotId())
                .addValue("source", value.source())
                .addValue("message", value.message())
                .addValue("sentiment", value.sentiment())
                .addValue("category", value.category())
                .addValue("intensity", value.intensity())
                .addValue("createdAt", timestamp(value.createdAt()));
        long id = insert("""
                INSERT INTO cle_feedback_entries
                (customer_id, pilot_id, source, message, sentiment, category, intensity, created_at)
                VALUES (:customerId, :pilotId, :source, :message, :sentiment, :category, :intensity, :createdAt)
                """, params);
        return new FeedbackEntry(id, value.customerId(), value.pilotId(), value.source(), value.message(),
                value.sentiment(), value.category(), value.intensity(), value.createdAt());
    }

    @Override
    public List<FeedbackEntry> findFeedback() {
        return jdbc.query("SELECT * FROM cle_feedback_entries ORDER BY created_at DESC", Map.of(),
                (rs, rowNum) -> new FeedbackEntry(rs.getLong("id"), nullableLong(rs, "customer_id"),
                        nullableLong(rs, "pilot_id"), rs.getString("source"), rs.getString("message"),
                        rs.getString("sentiment"), rs.getString("category"), nullableInteger(rs, "intensity"),
                        instant(rs, "created_at")));
    }

    @Override
    public Insight saveInsight(Insight value) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("title", value.title())
                .addValue("description", value.description())
                .addValue("evidence", value.evidence())
                .addValue("confidenceLevel", value.confidenceLevel().name())
                .addValue("relatedDomain", value.relatedDomain())
                .addValue("status", value.status().name())
                .addValue("createdAt", timestamp(value.createdAt()));
        long id = insert("""
                INSERT INTO cle_insights
                (title, description, evidence, confidence_level, related_domain, status, created_at)
                VALUES (:title, :description, :evidence, :confidenceLevel, :relatedDomain, :status, :createdAt)
                """, params);
        return new Insight(id, value.title(), value.description(), value.evidence(), value.confidenceLevel(),
                value.relatedDomain(), value.createdAt(), value.status());
    }

    @Override
    public List<Insight> findInsights() {
        return jdbc.query("SELECT * FROM cle_insights ORDER BY created_at DESC", Map.of(),
                (rs, rowNum) -> new Insight(rs.getLong("id"), rs.getString("title"),
                        rs.getString("description"), rs.getString("evidence"),
                        ConfidenceLevel.valueOf(rs.getString("confidence_level")),
                        rs.getString("related_domain"), instant(rs, "created_at"),
                        LearningStatus.valueOf(rs.getString("status"))));
    }

    @Override
    public DecisionRecord saveDecision(DecisionRecord value) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("decision", value.decision())
                .addValue("reason", value.reason())
                .addValue("evidence", value.evidence())
                .addValue("expectedImpact", value.expectedImpact())
                .addValue("result", value.result())
                .addValue("createdAt", timestamp(value.createdAt()))
                .addValue("reviewedAt", timestamp(value.reviewedAt()));
        long id = insert("""
                INSERT INTO cle_decision_records
                (decision, reason, evidence, expected_impact, result, created_at, reviewed_at)
                VALUES (:decision, :reason, :evidence, :expectedImpact, :result, :createdAt, :reviewedAt)
                """, params);
        return new DecisionRecord(id, value.decision(), value.reason(), value.evidence(),
                value.expectedImpact(), value.result(), value.createdAt(), value.reviewedAt());
    }

    @Override
    public List<DecisionRecord> findDecisions() {
        return jdbc.query("SELECT * FROM cle_decision_records ORDER BY created_at DESC", Map.of(),
                (rs, rowNum) -> new DecisionRecord(rs.getLong("id"), rs.getString("decision"),
                        rs.getString("reason"), rs.getString("evidence"), rs.getString("expected_impact"),
                        rs.getString("result"), instant(rs, "created_at"), instant(rs, "reviewed_at")));
    }

    @Override
    public PatternCandidate savePattern(PatternCandidate value) {
        MapSqlParameterSource params = patternParams(value);
        if (value.id() == null) {
            long id = insert("""
                    INSERT INTO cle_pattern_candidates
                    (pattern_type, description, evidence_count, confidence_score,
                     first_detected_at, last_detected_at, status)
                    VALUES (:patternType, :description, :evidenceCount, :confidenceScore,
                            :firstDetectedAt, :lastDetectedAt, :status)
                    """, params);
            return new PatternCandidate(id, value.patternType(), value.description(), value.evidenceCount(),
                    value.confidenceScore(), value.firstDetectedAt(), value.lastDetectedAt(), value.status());
        }
        params.addValue("id", value.id());
        jdbc.update("""
                UPDATE cle_pattern_candidates
                SET evidence_count=:evidenceCount, confidence_score=:confidenceScore,
                    last_detected_at=:lastDetectedAt, status=:status
                WHERE id=:id
                """, params);
        return value;
    }

    @Override
    public Optional<PatternCandidate> findPattern(String patternType, String description) {
        return first(jdbc.query("""
                SELECT * FROM cle_pattern_candidates
                WHERE pattern_type=:patternType AND description=:description
                """, Map.of("patternType", patternType, "description", description), patternMapper()));
    }

    @Override
    public List<PatternCandidate> findPatterns() {
        return jdbc.query("SELECT * FROM cle_pattern_candidates ORDER BY last_detected_at DESC",
                Map.of(), patternMapper());
    }

    @Override
    public RecommendationCandidate saveRecommendation(RecommendationCandidate value) {
        MapSqlParameterSource params = recommendationParams(value);
        if (value.id() == null) {
            long id = insert("""
                    INSERT INTO cle_recommendation_candidates
                    (title, description, recommendation_type, reason, evidence, risk_level,
                     requires_human_approval, status, created_at, reviewed_at, reviewed_by)
                    VALUES (:title, :description, :recommendationType, :reason, :evidence, :riskLevel,
                            :requiresHumanApproval, :status, :createdAt, :reviewedAt, :reviewedBy)
                    """, params);
            return new RecommendationCandidate(id, value.title(), value.description(),
                    value.recommendationType(), value.reason(), value.evidence(), value.riskLevel(),
                    true, value.status(), value.createdAt(), value.reviewedAt(), value.reviewedBy());
        }
        params.addValue("id", value.id());
        jdbc.update("""
                UPDATE cle_recommendation_candidates
                SET status=:status, reviewed_at=:reviewedAt, reviewed_by=:reviewedBy
                WHERE id=:id
                """, params);
        return value;
    }

    @Override
    public Optional<RecommendationCandidate> findRecommendation(Long id) {
        return first(jdbc.query("SELECT * FROM cle_recommendation_candidates WHERE id=:id",
                Map.of("id", id), recommendationMapper()));
    }

    @Override
    public Optional<RecommendationCandidate> findPendingRecommendation(String type, String evidence) {
        return first(jdbc.query("""
                SELECT * FROM cle_recommendation_candidates
                WHERE recommendation_type=:type AND evidence=:evidence AND status='PENDING_REVIEW'
                LIMIT 1
                """, Map.of("type", type, "evidence", evidence), recommendationMapper()));
    }

    @Override
    public List<RecommendationCandidate> findRecommendations() {
        return jdbc.query("SELECT * FROM cle_recommendation_candidates ORDER BY created_at DESC",
                Map.of(), recommendationMapper());
    }

    private MapSqlParameterSource observationParams(LearningObservation value) {
        return new MapSqlParameterSource()
                .addValue("sourceType", value.sourceType().name())
                .addValue("sourceId", value.sourceId())
                .addValue("category", value.category())
                .addValue("title", value.title())
                .addValue("description", value.description())
                .addValue("confidenceLevel", value.confidenceLevel().name())
                .addValue("impactLevel", value.impactLevel().name())
                .addValue("status", value.status().name())
                .addValue("createdAt", timestamp(value.createdAt()))
                .addValue("validatedAt", timestamp(value.validatedAt()))
                .addValue("validatedBy", value.validatedBy());
    }

    private MapSqlParameterSource patternParams(PatternCandidate value) {
        return new MapSqlParameterSource()
                .addValue("patternType", value.patternType())
                .addValue("description", value.description())
                .addValue("evidenceCount", value.evidenceCount())
                .addValue("confidenceScore", value.confidenceScore())
                .addValue("firstDetectedAt", timestamp(value.firstDetectedAt()))
                .addValue("lastDetectedAt", timestamp(value.lastDetectedAt()))
                .addValue("status", value.status().name());
    }

    private MapSqlParameterSource recommendationParams(RecommendationCandidate value) {
        return new MapSqlParameterSource()
                .addValue("title", value.title())
                .addValue("description", value.description())
                .addValue("recommendationType", value.recommendationType())
                .addValue("reason", value.reason())
                .addValue("evidence", value.evidence())
                .addValue("riskLevel", value.riskLevel().name())
                .addValue("requiresHumanApproval", true)
                .addValue("status", value.status().name())
                .addValue("createdAt", timestamp(value.createdAt()))
                .addValue("reviewedAt", timestamp(value.reviewedAt()))
                .addValue("reviewedBy", value.reviewedBy());
    }

    private RowMapper<LearningObservation> observationMapper() {
        return (rs, rowNum) -> new LearningObservation(rs.getLong("id"),
                SourceType.valueOf(rs.getString("source_type")), rs.getString("source_id"),
                rs.getString("category"), rs.getString("title"), rs.getString("description"),
                ConfidenceLevel.valueOf(rs.getString("confidence_level")),
                ImpactLevel.valueOf(rs.getString("impact_level")),
                LearningStatus.valueOf(rs.getString("status")), instant(rs, "created_at"),
                instant(rs, "validated_at"), rs.getString("validated_by"));
    }

    private RowMapper<PatternCandidate> patternMapper() {
        return (rs, rowNum) -> new PatternCandidate(rs.getLong("id"), rs.getString("pattern_type"),
                rs.getString("description"), rs.getLong("evidence_count"),
                rs.getDouble("confidence_score"), instant(rs, "first_detected_at"),
                instant(rs, "last_detected_at"), LearningStatus.valueOf(rs.getString("status")));
    }

    private RowMapper<RecommendationCandidate> recommendationMapper() {
        return (rs, rowNum) -> new RecommendationCandidate(rs.getLong("id"), rs.getString("title"),
                rs.getString("description"), rs.getString("recommendation_type"), rs.getString("reason"),
                rs.getString("evidence"), ImpactLevel.valueOf(rs.getString("risk_level")),
                rs.getBoolean("requires_human_approval"),
                RecommendationStatus.valueOf(rs.getString("status")), instant(rs, "created_at"),
                instant(rs, "reviewed_at"), rs.getString("reviewed_by"));
    }

    private long insert(String sql, MapSqlParameterSource params) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(sql, params, keys, new String[]{"id"});
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("Database did not return a generated id");
        }
        return key.longValue();
    }

    private <T> Optional<T> first(List<T> values) {
        return values.stream().findFirst();
    }

    private Timestamp timestamp(Instant value) {
        return value == null ? null : Timestamp.from(value);
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }

    private Long nullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private Integer nullableInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
