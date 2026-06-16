package com.cognitaria.maximo.core.validation.application.usecase;

import com.cognitaria.maximo.core.learning.application.usecase.PilotLearningRecorder;
import com.cognitaria.maximo.core.validation.domain.model.Interview;
import com.cognitaria.maximo.core.validation.domain.model.LetterOfIntent;
import com.cognitaria.maximo.core.validation.domain.model.Opportunity;
import com.cognitaria.maximo.core.validation.domain.model.PainPoint;
import com.cognitaria.maximo.core.validation.domain.model.Pilot;
import com.cognitaria.maximo.core.validation.domain.model.PilotMetric;
import com.cognitaria.maximo.core.validation.domain.model.PotentialCustomer;
import com.cognitaria.maximo.core.validation.domain.model.ValidationEvidence;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.InterviewRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.LetterOfIntentRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.OpportunityRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PainPointRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PilotMetricRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PilotRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PotentialCustomerRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.ValidationEvidenceRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ValidationService {
    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);

    private final PotentialCustomerRepository customers;
    private final InterviewRepository interviews;
    private final PainPointRepository painPoints;
    private final OpportunityRepository opportunities;
    private final LetterOfIntentRepository letters;
    private final PilotRepository pilots;
    private final PilotMetricRepository pilotMetrics;
    private final ValidationEvidenceRepository evidence;
    private final PilotLearningRecorder learningRecorder;

    public ValidationService(
            PotentialCustomerRepository customers,
            InterviewRepository interviews,
            PainPointRepository painPoints,
            OpportunityRepository opportunities,
            LetterOfIntentRepository letters,
            PilotRepository pilots,
            PilotMetricRepository pilotMetrics,
            ValidationEvidenceRepository evidence,
            PilotLearningRecorder learningRecorder) {
        this.customers = customers;
        this.interviews = interviews;
        this.painPoints = painPoints;
        this.opportunities = opportunities;
        this.letters = letters;
        this.pilots = pilots;
        this.pilotMetrics = pilotMetrics;
        this.evidence = evidence;
        this.learningRecorder = learningRecorder;
    }

    public PotentialCustomer createPotentialCustomer(CreatePotentialCustomer command) {
        return customers.save(new PotentialCustomer(command.name(), command.contactName(), command.email(), command.phone(), command.segment(), command.city()));
    }

    @Transactional(readOnly = true)
    public List<PotentialCustomer> listPotentialCustomers() {
        return customers.findAll();
    }

    public Interview createInterview(CreateInterview command) {
        return interviews.save(new Interview(command.customerId(), command.interviewer(), command.interviewDate(), command.segment(), command.problemSummary(), command.notes()));
    }

    @Transactional(readOnly = true)
    public List<Interview> listInterviews(Long customerId) {
        if (customerId != null) {
            return interviews.findByCustomerIdOrderByCreatedAtDesc(customerId);
        }
        return interviews.findAll();
    }

    public PainPoint registerPainPoint(CreatePainPoint command) {
        return painPoints.save(new PainPoint(command.customerId(), command.interviewId(), command.category(), command.description(), defaultValue(command.severity(), "MEDIUM")));
    }

    @Transactional(readOnly = true)
    public List<PainPoint> listPainPoints(Long customerId, Long interviewId) {
        if (interviewId != null) {
            return painPoints.findByInterviewId(interviewId);
        }
        if (customerId != null) {
            return painPoints.findByCustomerId(customerId);
        }
        return painPoints.findAll();
    }

    public Opportunity registerOpportunity(CreateOpportunity command) {
        return opportunities.save(new Opportunity(command.customerId(), command.title(), command.description(), command.estimatedValue(), defaultValue(command.status(), "OPEN")));
    }

    @Transactional(readOnly = true)
    public List<Opportunity> listOpportunities(Long customerId) {
        if (customerId != null) {
            return opportunities.findByCustomerId(customerId);
        }
        return opportunities.findAll();
    }

    public LetterOfIntent registerLetterOfIntent(CreateLetterOfIntent command) {
        return letters.save(new LetterOfIntent(command.customerId(), command.title(), command.scopeSummary(), command.estimatedValue(), command.evidenceUri(), defaultValue(command.status(), "DRAFT")));
    }

    @Transactional(readOnly = true)
    public List<LetterOfIntent> listLettersOfIntent(Long customerId) {
        if (customerId != null) {
            return letters.findByCustomerId(customerId);
        }
        return letters.findAll();
    }

    public Pilot registerPilot(CreatePilot command) {
        return pilots.save(new Pilot(command.customerId(), command.name(), command.vertical(), command.objective(), command.successCriteria(), command.startDate(), command.endDate(), defaultValue(command.status(), "PLANNED")));
    }

    @Transactional(readOnly = true)
    public List<Pilot> listPilots(Long customerId) {
        if (customerId != null) {
            return pilots.findByCustomerId(customerId);
        }
        return pilots.findAll();
    }

    public PilotMetric registerPilotMetric(CreatePilotMetric command) {
        PilotMetric metric = pilotMetrics.save(new PilotMetric(command.pilotId(), command.metricName(), command.metricValue(), command.metricUnit(), command.measuredAt()));
        try {
            learningRecorder.recordPilotMetric(metric.getId(), metric.getPilotId(), metric.getMetricName(),
                    metric.getMetricValue(), metric.getUnit(), metric.getMeasuredAt());
        } catch (RuntimeException ex) {
            log.warn("Learning capture failed for pilot metric pilotId={} metric={}",
                    metric.getPilotId(), metric.getMetricName(), ex);
        }
        return metric;
    }

    @Transactional(readOnly = true)
    public List<PilotMetric> listPilotMetrics(Long pilotId) {
        if (pilotId != null) {
            return pilotMetrics.findByPilotId(pilotId);
        }
        return pilotMetrics.findAll();
    }

    public ValidationEvidence registerEvidence(CreateValidationEvidence command) {
        return evidence.save(new ValidationEvidence(command.customerId(), command.pilotId(), command.evidenceType(), command.title(), command.uri(), command.notes()));
    }

    @Transactional(readOnly = true)
    public List<ValidationEvidence> listEvidence(Long customerId, Long pilotId) {
        if (pilotId != null) {
            return evidence.findByPilotId(pilotId);
        }
        if (customerId != null) {
            return evidence.findByCustomerId(customerId);
        }
        return evidence.findAll();
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    public record CreatePotentialCustomer(String name, String contactName, String email, String phone, String segment, String city) {
    }

    public record CreateInterview(Long customerId, String interviewer, LocalDate interviewDate, String segment, String problemSummary, String notes) {
    }

    public record CreatePainPoint(Long customerId, Long interviewId, String category, String description, String severity) {
    }

    public record CreateOpportunity(Long customerId, String title, String description, BigDecimal estimatedValue, String status) {
    }

    public record CreateLetterOfIntent(Long customerId, String title, String scopeSummary, BigDecimal estimatedValue, String evidenceUri, String status) {
    }

    public record CreatePilot(Long customerId, String name, String vertical, String objective, String successCriteria, LocalDate startDate, LocalDate endDate, String status) {
    }

    public record CreatePilotMetric(Long pilotId, String metricName, BigDecimal metricValue, String metricUnit, Instant measuredAt) {
    }

    public record CreateValidationEvidence(Long customerId, Long pilotId, String evidenceType, String title, String uri, String notes) {
    }
}
