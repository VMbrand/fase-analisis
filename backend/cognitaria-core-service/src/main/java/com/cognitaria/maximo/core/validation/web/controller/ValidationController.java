package com.cognitaria.maximo.core.validation.web.controller;

import com.cognitaria.maximo.core.validation.application.usecase.ValidationService;
import com.cognitaria.maximo.core.validation.domain.model.Interview;
import com.cognitaria.maximo.core.validation.domain.model.LetterOfIntent;
import com.cognitaria.maximo.core.validation.domain.model.Opportunity;
import com.cognitaria.maximo.core.validation.domain.model.PainPoint;
import com.cognitaria.maximo.core.validation.domain.model.Pilot;
import com.cognitaria.maximo.core.validation.domain.model.PilotMetric;
import com.cognitaria.maximo.core.validation.domain.model.PotentialCustomer;
import com.cognitaria.maximo.core.validation.domain.model.ValidationEvidence;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ValidationController {

    private final ValidationService validationService;

    public ValidationController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping("/potential-customers")
    public ResponseEntity<PotentialCustomer> createPotentialCustomer(@Valid @RequestBody CreatePotentialCustomerRequest request) {
        PotentialCustomer customer = validationService.createPotentialCustomer(new ValidationService.CreatePotentialCustomer(
                request.name(), request.contactName(), request.email(), request.phone(), request.segment(), request.city()));
        return ResponseEntity.created(URI.create("/api/v1/potential-customers/" + customer.getId())).body(customer);
    }

    @GetMapping("/potential-customers")
    public List<PotentialCustomer> listPotentialCustomers() {
        return validationService.listPotentialCustomers();
    }

    @PostMapping("/interviews")
    public ResponseEntity<Interview> createInterview(@Valid @RequestBody CreateInterviewRequest request) {
        Interview interview = validationService.createInterview(new ValidationService.CreateInterview(
                request.customerId(), request.interviewer(), request.interviewDate(), request.segment(), request.problemSummary(), request.notes()));
        return ResponseEntity.created(URI.create("/api/v1/interviews/" + interview.getId())).body(interview);
    }

    @GetMapping("/interviews")
    public List<Interview> listInterviews(@RequestParam(required = false) Long customerId) {
        return validationService.listInterviews(customerId);
    }

    @PostMapping("/pain-points")
    public ResponseEntity<PainPoint> registerPainPoint(@Valid @RequestBody CreatePainPointRequest request) {
        PainPoint painPoint = validationService.registerPainPoint(new ValidationService.CreatePainPoint(
                request.customerId(), request.interviewId(), request.category(), request.description(), request.severity()));
        return ResponseEntity.created(URI.create("/api/v1/pain-points/" + painPoint.getId())).body(painPoint);
    }

    @GetMapping("/pain-points")
    public List<PainPoint> listPainPoints(@RequestParam(required = false) Long customerId, @RequestParam(required = false) Long interviewId) {
        return validationService.listPainPoints(customerId, interviewId);
    }

    @PostMapping("/opportunities")
    public ResponseEntity<Opportunity> registerOpportunity(@Valid @RequestBody CreateOpportunityRequest request) {
        Opportunity opportunity = validationService.registerOpportunity(new ValidationService.CreateOpportunity(
                request.customerId(), request.title(), request.description(), request.estimatedValue(), request.status()));
        return ResponseEntity.created(URI.create("/api/v1/opportunities/" + opportunity.getId())).body(opportunity);
    }

    @GetMapping("/opportunities")
    public List<Opportunity> listOpportunities(@RequestParam(required = false) Long customerId) {
        return validationService.listOpportunities(customerId);
    }

    @PostMapping("/letters-of-intent")
    public ResponseEntity<LetterOfIntent> registerLetterOfIntent(@Valid @RequestBody CreateLetterOfIntentRequest request) {
        LetterOfIntent letter = validationService.registerLetterOfIntent(new ValidationService.CreateLetterOfIntent(
                request.customerId(), request.title(), request.scopeSummary(), request.estimatedValue(), request.evidenceUri(), request.status()));
        return ResponseEntity.created(URI.create("/api/v1/letters-of-intent/" + letter.getId())).body(letter);
    }

    @GetMapping("/letters-of-intent")
    public List<LetterOfIntent> listLettersOfIntent(@RequestParam(required = false) Long customerId) {
        return validationService.listLettersOfIntent(customerId);
    }

    @PostMapping("/pilots")
    public ResponseEntity<Pilot> registerPilot(@Valid @RequestBody CreatePilotRequest request) {
        Pilot pilot = validationService.registerPilot(new ValidationService.CreatePilot(
                request.customerId(), request.name(), request.vertical(), request.objective(), request.successCriteria(), request.startDate(), request.endDate(), request.status()));
        return ResponseEntity.created(URI.create("/api/v1/pilots/" + pilot.getId())).body(pilot);
    }

    @GetMapping("/pilots")
    public List<Pilot> listPilots(@RequestParam(required = false) Long customerId) {
        return validationService.listPilots(customerId);
    }

    @PostMapping("/pilot-metrics")
    public ResponseEntity<PilotMetric> registerPilotMetric(@Valid @RequestBody CreatePilotMetricRequest request) {
        PilotMetric metric = validationService.registerPilotMetric(new ValidationService.CreatePilotMetric(
                request.pilotId(), request.metricName(), request.metricValue(), request.metricUnit(), request.measuredAt()));
        return ResponseEntity.created(URI.create("/api/v1/pilot-metrics/" + metric.getId())).body(metric);
    }

    @GetMapping("/pilot-metrics")
    public List<PilotMetric> listPilotMetrics(@RequestParam(required = false) Long pilotId) {
        return validationService.listPilotMetrics(pilotId);
    }

    @PostMapping("/validation-evidence")
    public ResponseEntity<ValidationEvidence> registerEvidence(@Valid @RequestBody CreateValidationEvidenceRequest request) {
        ValidationEvidence evidence = validationService.registerEvidence(new ValidationService.CreateValidationEvidence(
                request.customerId(), request.pilotId(), request.evidenceType(), request.title(), request.uri(), request.notes()));
        return ResponseEntity.created(URI.create("/api/v1/validation-evidence/" + evidence.getId())).body(evidence);
    }

    @GetMapping("/validation-evidence")
    public List<ValidationEvidence> listEvidence(@RequestParam(required = false) Long customerId, @RequestParam(required = false) Long pilotId) {
        return validationService.listEvidence(customerId, pilotId);
    }

    public record CreatePotentialCustomerRequest(@NotBlank String name, String contactName, String email, String phone, String segment, String city) {
    }

    public record CreateInterviewRequest(@NotNull Long customerId, String interviewer, LocalDate interviewDate, @NotBlank String segment, @NotBlank String problemSummary, String notes) {
    }

    public record CreatePainPointRequest(@NotNull Long customerId, Long interviewId, @NotBlank String category, @NotBlank String description, String severity) {
    }

    public record CreateOpportunityRequest(@NotNull Long customerId, @NotBlank String title, String description, BigDecimal estimatedValue, String status) {
    }

    public record CreateLetterOfIntentRequest(@NotNull Long customerId, @NotBlank String title, String scopeSummary, BigDecimal estimatedValue, String evidenceUri, String status) {
    }

    public record CreatePilotRequest(@NotNull Long customerId, @NotBlank String name, @NotBlank String vertical, @NotBlank String objective, String successCriteria, LocalDate startDate, LocalDate endDate, String status) {
    }

    public record CreatePilotMetricRequest(@NotNull Long pilotId, @NotBlank String metricName, @NotNull BigDecimal metricValue, String metricUnit, Instant measuredAt) {
    }

    public record CreateValidationEvidenceRequest(Long customerId, Long pilotId, @NotBlank String evidenceType, @NotBlank String title, String uri, String notes) {
    }
}
