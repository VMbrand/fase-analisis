# Learning Automation Roadmap

## Principle

JARVIS should learn from events, decisions, automations and user feedback, but it must not execute dangerous actions autonomously.

## Current Scaffold

Implemented inside `backend/ai-gateway` to avoid a premature microservice.

Endpoints:

```text
GET  /api/v1/learning/patterns
GET  /api/v1/learning/suggestions
POST /api/v1/learning/feedback
```

Current mode:

- Heuristic/statistical.
- In-memory feedback.
- Reads recent events through Event Service when available.
- Produces suggestions only.

## Components

| Component | Current Location | Purpose |
|-----------|------------------|---------|
| EventPatternAnalyzer | `LearningService.patterns()` | Counts events by type/device |
| FeatureExtractor | planned | Extract time, frequency, payload values |
| AutomationSuggestionService | `LearningService.suggestions()` | Suggests safe next steps |
| FeedbackRecorder | `LearningService.recordFeedback()` | Stores accept/reject feedback |
| LearningMemoryRepository | planned | Persist learning memory |

## Phases

### Phase 0: Data Collection

- Collect events.
- Collect chat commands.
- Collect automation proposals.
- Collect accept/reject feedback.

### Phase 1: Heuristics And Statistics

- Frequency by event type.
- Frequency by device.
- Temperature averages by time window.
- Repeated commands.
- Automation dry-run proposals.

### Phase 2: Simple Models

- Anomaly detection with thresholds.
- Clustering of common event sequences.
- Rule recommendation scoring.

### Phase 3: Evolution With Feedback

- Weight suggestions by user feedback.
- Reduce repeated rejected suggestions.
- Explain why a rule is recommended.

### Phase 4: Semi-Autonomous Automation

- Human approval required.
- Risk scoring.
- Rollback and disable switch.
- Audit trail for every decision.

## Safety Rules

- No dangerous actuator command without confirmation.
- Suggestions must be explainable.
- Learning decisions must be auditable.
- Feedback must be reversible or superseded.
- The system must clearly show simulated vs real data.

## Test Commands

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/learning/patterns
Invoke-RestMethod http://localhost:8087/api/v1/learning/suggestions

$feedback = @{
  suggestionId = "sug_review_repeated_events"
  feedback = "accepted"
  source = "manual_test"
} | ConvertTo-Json

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/learning/feedback `
  -ContentType "application/json" `
  -Body $feedback
```
